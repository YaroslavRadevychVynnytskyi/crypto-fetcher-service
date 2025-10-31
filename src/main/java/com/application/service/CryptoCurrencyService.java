package com.application.service;

import com.application.dto.api.CryptoRateResponseDto;
import com.application.dto.internal.CryptoCurrencyRateDto;
import com.application.dto.internal.CryptoSupplierData;
import com.application.model.entity.CryptoCurrencyRateEntity;
import com.application.model.enums.CryptoCurrency;
import com.application.model.enums.FiatCurrency;
import com.application.repository.CryptoCurrencyRateRepository;
import com.application.supplier.CryptoCurrencySupplier;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class CryptoCurrencyService {

    private final List<CryptoCurrencySupplier> cryptoCurrencySuppliers;
    private final CryptoCurrencyRateRepository currencyRateRepository;

    public Mono<CryptoRateResponseDto> fetchRates(List<String> cryptos, List<String> fiats) {
        List<CryptoCurrency> cryptoCurrencies = mapToSystemEnums(cryptos, CryptoCurrency::fromString);
        List<FiatCurrency> fiatCurrencies = mapToSystemEnums(fiats, FiatCurrency::fromString);

        log.info("Fetching rates from {} suppliers", cryptoCurrencySuppliers.size());

        return fetchFromSuppliers(cryptoCurrencies, fiatCurrencies)
                .collectList()
                .flatMap(supplierDataList -> {
                    if (!supplierDataList.isEmpty()) {
                        log.info("Successfully fetched data from {} suppliers", supplierDataList.size());
                        return saveToDatabase(supplierDataList)
                                .then(Mono.just(new CryptoRateResponseDto(supplierDataList, LocalDateTime.now())));
                    } else {
                        log.warn("All suppliers failed, falling back to database");
                        return fetchFromDatabase(cryptoCurrencies, fiatCurrencies);
                    }
                });
    }

    private Flux<CryptoSupplierData> fetchFromSuppliers(List<CryptoCurrency> cryptos, List<FiatCurrency> fiats) {
        return Flux.fromIterable(cryptoCurrencySuppliers)
                .flatMap(supplier ->
                        supplier.fetchRates(cryptos, fiats)
                                .collectList()
                                .map(rates -> new CryptoSupplierData(supplier.getSupplierName(), rates))
                                .doOnSuccess(_ -> log.info("Fetched rates from {} supplier", supplier.getSupplierName()))
                                .onErrorResume(error -> {
                                    log.error("Error fetching from supplier {}: {}", supplier.getSupplierName(), error.getMessage());
                                    return Mono.empty();
                                })
                );
    }

    private Mono<CryptoRateResponseDto> fetchFromDatabase(List<CryptoCurrency> cryptos, List<FiatCurrency> fiats) {
        return currencyRateRepository.findLatestRates(cryptos, fiats)
                .collectList()
                .flatMap(rates -> {
                    if (!rates.isEmpty()) {
                        log.info("Retrieved {} cached rates from database", rates.size());
                        List<CryptoSupplierData> supplierDataList = groupBySupplier(rates);
                        return Mono.just(new CryptoRateResponseDto(supplierDataList, LocalDateTime.now()));
                    } else {
                        log.warn("No cached rates present in database. Returning empty response");
                        return Mono.just(createEmptyResponse());
                    }
                });
    }

    //TODO: refactor
    private CryptoRateResponseDto createEmptyResponse() {
        List<CryptoSupplierData> emptySupplierData = cryptoCurrencySuppliers.stream()
                .map(supplier -> new CryptoSupplierData(supplier.getSupplierName(), Collections.emptyList()))
                .toList();

        return new CryptoRateResponseDto(emptySupplierData, LocalDateTime.now());
    }

    private Mono<Void> saveToDatabase(List<CryptoSupplierData> supplierDataList) {
        return Flux.fromIterable(supplierDataList)
                .flatMap(supplierData ->
                        Flux.fromIterable(supplierData.getRates())
                                .map(rate -> CryptoCurrencyRateEntity.builder()
                                        .supplier(supplierData.getSupplierName())
                                        .cryptoCurrency(rate.getCryptoCurrency().name())
                                        .fiatCurrency(rate.getFiatCurrency().name())
                                        .rate(rate.getRate())
                                        .timestamp(rate.getTimestamp())
                                        .build()
                                )
                )
                .flatMap(currencyRateRepository::save)
                .doOnComplete(() -> log.info("Successfully saved rate to database"))
                .then();
    }

    private List<CryptoSupplierData> groupBySupplier(List<CryptoCurrencyRateEntity> rates) {
        return rates.stream()
                .collect(Collectors.groupingBy(CryptoCurrencyRateEntity::getSupplier))
                .entrySet().stream()
                .map(entry -> {
                    String supplierName = entry.getKey();
                    List<CryptoCurrencyRateDto> rateDtos = entry.getValue().stream()
                            .map(rate -> new CryptoCurrencyRateDto(
                                    CryptoCurrency.fromString(rate.getCryptoCurrency()).orElse(null),
                                    FiatCurrency.fromString(rate.getFiatCurrency()).orElse(null),
                                    rate.getRate(),
                                    rate.getTimestamp()
                            ))
                            .toList();
                    return new CryptoSupplierData(supplierName, rateDtos);
                })
                .toList();
    }

    private <T> List<T> mapToSystemEnums(List<String> currencies, Function<String, Optional<T>> mapper) {
        return currencies.stream()
                .map(mapper)
                .filter(Optional::isPresent)
                .map(Optional::get)
                .toList();
    }
}

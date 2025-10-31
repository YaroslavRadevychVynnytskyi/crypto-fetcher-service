package com.application.supplier.impl;

import com.application.dto.internal.CryptoCurrencyRateDto;
import com.application.model.enums.CryptoCurrency;
import com.application.model.enums.FiatCurrency;
import com.application.supplier.CryptoCurrencySupplier;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Slf4j
@Component
public class BinanceSupplier implements CryptoCurrencySupplier {
    private final WebClient webClient;

    public BinanceSupplier(WebClient.Builder webClientBuilder,
                           @Value("${suppliers.binance.url}") String apiUrl) {
        webClient = webClientBuilder.baseUrl(apiUrl).build();
    }

    @Override
    public String getSupplierName() {
        return "Binance";
    }

    @Override
    public Flux<CryptoCurrencyRateDto> fetchRates(List<CryptoCurrency> cryptos, List<FiatCurrency> fiats) {
        return Flux.fromIterable(cryptos)
                .flatMap(crypto -> Flux.fromIterable(fiats)
                        .flatMap(currency -> fetchPair(crypto, currency)))
                .onErrorResume(error -> {
                    log.error("Binance error: " + error.getMessage());
                    return Flux.empty();
                });
    }

    private Flux<CryptoCurrencyRateDto> fetchPair(CryptoCurrency crypto, FiatCurrency currency) {
        String symbol = crypto.getBinanceSymbol() + currency.getBinanceSymbol();

        return webClient.get()
                .uri("/ticker/price?symbol=" + symbol)
                .retrieve()
                .bodyToMono(Map.class)
                .map(response -> {
                    BigDecimal price = new BigDecimal(response.get("price").toString());
                    return new CryptoCurrencyRateDto(
                            crypto,
                            currency,
                            price,
                            LocalDateTime.now()
                    );
                })
                .flux();
    }
}

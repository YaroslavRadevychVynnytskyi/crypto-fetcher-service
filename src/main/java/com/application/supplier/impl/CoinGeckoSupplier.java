package com.application.supplier.impl;

import com.application.dto.internal.CryptoCurrencyRateDto;
import com.application.model.enums.CryptoCurrency;
import com.application.model.enums.FiatCurrency;
import com.application.supplier.CryptoCurrencySupplier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Component
public class CoinGeckoSupplier implements CryptoCurrencySupplier {
    private final WebClient webClient;

    public CoinGeckoSupplier(WebClient.Builder webClientBuilder,
                             @Value("${suppliers.coingecko.url}") String apiUrl) {
        webClient = webClientBuilder.baseUrl(apiUrl).build();
    }

    @Override
    public String getSupplierName() {
        return "CoinGecko";
    }

    @Override
    public Flux<CryptoCurrencyRateDto> fetchRates(List<CryptoCurrency> cryptos, List<FiatCurrency> fiats) {
        return webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/simple/price")
                        .queryParam("ids", CryptoCurrency.toCoinGeckoIds(cryptos))
                        .queryParam("vs_currencies", FiatCurrency.toCoinGeckoIds(fiats))
                        .build())
                .retrieve()
                .bodyToMono(Map.class)
                .flatMapMany(this::parseResponse)
                .onErrorResume(error -> {
                    System.err.println("CoinGecko error: " + error);
                    return Flux.empty();
                });
    }

    private Flux<CryptoCurrencyRateDto> parseResponse(Map<String, Map<String, Object>> apiResponse) {
        LocalDateTime timestamp = LocalDateTime.now();

        return Flux.fromIterable(apiResponse.entrySet())
                .flatMap(cryptoEntry -> {
                    String crypto = cryptoEntry.getKey();
                    Map<String, Object> prices = cryptoEntry.getValue();

                    return Flux.fromIterable(prices.entrySet())
                            .map(priceEntry -> new CryptoCurrencyRateDto(
                                    CryptoCurrency.fromCoinGeckoString(crypto).orElse(null),
                                    FiatCurrency.fromString(priceEntry.getKey()).orElse(null),
                                    new BigDecimal(String.valueOf(priceEntry.getValue().toString())),
                                    timestamp
                            ));
                });
    }

}

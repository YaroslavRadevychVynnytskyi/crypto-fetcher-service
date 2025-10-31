package com.application.model.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RequiredArgsConstructor
@Getter
public enum FiatCurrency {

    USD("usd", "USDT"),
    EUR("eur", "EUR"),
    GBP("gbp", "GBP"),
    UAH("uah", "UAH");

    private final String coinGeckoId;
    private final String binanceSymbol;

    public static Optional<FiatCurrency> fromString(String fiatCurrency) {
        return Arrays.stream(values())
                .filter(fiat -> fiat.name().equalsIgnoreCase(fiatCurrency))
                .findFirst();
    }

    public static String toCoinGeckoIds(List<FiatCurrency> fiats) {
        return fiats.stream()
                .map(FiatCurrency::getCoinGeckoId)
                .collect(Collectors.joining(","));
    }
}


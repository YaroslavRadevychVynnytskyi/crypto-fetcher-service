package com.application.model.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RequiredArgsConstructor
@Getter
public enum CryptoCurrency {

    BTC("bitcoin", "BTC"),
    ETH("ethereum", "ETH"),
    ADA("cardano", "ADA"),
    SOL("solana", "SOL"),
    DOT("polkadot", "DOT"),
    XRP("ripple", "XRP"),
    DOGE("dogecoin", "DOGE");

    private final String coinGeckoId;
    private final String binanceSymbol;

    public static Optional<CryptoCurrency> fromString(String cryptoCurrency) {
        return Arrays.stream(values())
                .filter(crypto -> crypto.name().equalsIgnoreCase(cryptoCurrency))
                .findFirst();
    }

    public static Optional<CryptoCurrency> fromCoinGeckoString(String cryptoCurrency) {
        return Arrays.stream(values())
                .filter(crypto -> crypto.coinGeckoId.equals(cryptoCurrency))
                .findFirst();
    }

    public static String toCoinGeckoIds(List<CryptoCurrency> cryptos) {
        return cryptos.stream()
                .map(CryptoCurrency::getCoinGeckoId)
                .collect(Collectors.joining(","));
    }
}

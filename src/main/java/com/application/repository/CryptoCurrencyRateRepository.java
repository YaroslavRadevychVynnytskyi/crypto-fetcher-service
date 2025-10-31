package com.application.repository;

import com.application.model.entity.CryptoCurrencyRateEntity;
import com.application.model.enums.CryptoCurrency;
import com.application.model.enums.FiatCurrency;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.UUID;

public interface CryptoCurrencyRateRepository extends ReactiveCrudRepository<CryptoCurrencyRateEntity, UUID> {
    @Query("""
            SELECT DISTINCT ON (supplier, crypto_currency, fiat_currency) *
            FROM crypto_currency_rates
            WHERE crypto_currency IN (:cryptos) AND fiat_currency IN (:fiats)  
            ORDER BY supplier, crypto_currency, fiat_currency, time_stamp DESC
            """)
    Flux<CryptoCurrencyRateEntity> findLatestRates(List<CryptoCurrency> cryptos, List<FiatCurrency> fiats);
}

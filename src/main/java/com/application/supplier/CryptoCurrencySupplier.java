package com.application.supplier;

import com.application.dto.internal.CryptoCurrencyRateDto;
import com.application.model.enums.CryptoCurrency;
import com.application.model.enums.FiatCurrency;
import reactor.core.publisher.Flux;

import java.util.List;

public interface CryptoCurrencySupplier {
    String getSupplierName();

    Flux<CryptoCurrencyRateDto> fetchRates(List<CryptoCurrency> cryptos, List<FiatCurrency> fiats);
}

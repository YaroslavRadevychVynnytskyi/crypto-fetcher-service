package com.application.dto.internal;

import com.application.model.enums.CryptoCurrency;
import com.application.model.enums.FiatCurrency;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CryptoCurrencyRateDto {
    private CryptoCurrency cryptoCurrency;
    private FiatCurrency fiatCurrency;
    private BigDecimal rate;
    private LocalDateTime timestamp;
}

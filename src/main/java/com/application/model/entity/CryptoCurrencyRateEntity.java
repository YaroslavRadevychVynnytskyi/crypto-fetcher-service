package com.application.model.entity;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@Table("crypto_currency_rates")
public class CryptoCurrencyRateEntity {
    @Id
    private Long id;
    private String supplier;
    private String cryptoCurrency;
    private String fiatCurrency;
    private BigDecimal rate;
    @Column("time_stamp")
    private LocalDateTime timestamp;
}

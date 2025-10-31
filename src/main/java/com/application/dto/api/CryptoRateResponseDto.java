package com.application.dto.api;

import com.application.dto.internal.CryptoSupplierData;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CryptoRateResponseDto {
    private List<CryptoSupplierData> suppliersData;
    private LocalDateTime timestamp;
}

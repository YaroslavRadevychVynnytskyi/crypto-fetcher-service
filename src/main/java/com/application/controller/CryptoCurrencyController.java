package com.application.controller;

import com.application.dto.api.CryptoRateResponseDto;
import com.application.service.CryptoCurrencyService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.util.List;

@RestController
@RequestMapping("/api/v1/currencies-rate")
@RequiredArgsConstructor
public class CryptoCurrencyController {

    private final CryptoCurrencyService cryptoCurrencyService;

    @GetMapping
    public Mono<CryptoRateResponseDto> fetchRates(@RequestParam(defaultValue = "BTC,ETH") List<String> cryptos,
                                                  @RequestParam(defaultValue = "USD,UAH") List<String> fiats) {
        return cryptoCurrencyService.fetchRates(cryptos, fiats);
    }

}

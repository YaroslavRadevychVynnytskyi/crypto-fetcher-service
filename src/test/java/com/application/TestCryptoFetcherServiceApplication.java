package com.application;

import org.springframework.boot.SpringApplication;

public class TestCryptoFetcherServiceApplication {

    public static void main(String[] args) {
        SpringApplication.from(CryptoFetcherServiceApplication::main).with(TestcontainersConfiguration.class).run(args);
    }

}

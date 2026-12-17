package com.spendwise.service;

import java.math.BigDecimal;
import java.util.Locale;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class ExchangeRateService {
    private static final String FRANKFURTER_BASE_URL = "https://api.frankfurter.dev";

    private final RestClient restClient;

    public ExchangeRateService(RestClient.Builder restClientBuilder) {
        this.restClient = restClientBuilder
                .baseUrl(FRANKFURTER_BASE_URL)
                .build();
    }

    public BigDecimal getRate(String sourceCurrency, String targetCurrency) {
        FrankfurterRateResponse response = restClient
                .get()
                .uri(
                        "/v2/rate/{source}/{target}",
                        sourceCurrency.toLowerCase(Locale.ROOT),
                        targetCurrency.toLowerCase(Locale.ROOT))
                .retrieve()
                .body(FrankfurterRateResponse.class);

        if (response == null || response.rate() == null) {
            throw new IllegalStateException(
                    "Frankfurter returned no exchange rate for "
                            + sourceCurrency + " to " + targetCurrency);
        }

        return response.rate();
    }

    private record FrankfurterRateResponse(BigDecimal rate) {
    }
}

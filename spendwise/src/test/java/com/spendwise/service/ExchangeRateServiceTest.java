package com.spendwise.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

class ExchangeRateServiceTest {

    @Test
    void getRate_shouldReadFrankfurterDecimalRate() {
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        ExchangeRateService service = new ExchangeRateService(builder);

        server.expect(requestTo(
                "https://api.frankfurter.dev/v2/rate/usd/inr"))
                .andRespond(withSuccess(
                        "{\"date\":\"2026-12-17\",\"base\":\"USD\",\"quote\":\"INR\",\"rate\":91.97}",
                        MediaType.APPLICATION_JSON));

        assertEquals(
                0,
                new BigDecimal("91.97")
                        .compareTo(service.getRate("USD", "INR")));
        server.verify();
    }
}

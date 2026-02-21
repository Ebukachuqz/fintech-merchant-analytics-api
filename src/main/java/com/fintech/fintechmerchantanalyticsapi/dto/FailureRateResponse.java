package com.fintech.fintechmerchantanalyticsapi.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@AllArgsConstructor
public class FailureRateResponse {

    private final String product;

    @JsonProperty("failure_rate")
    private final BigDecimal failureRate;
}
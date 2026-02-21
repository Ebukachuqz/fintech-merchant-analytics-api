package com.fintech.fintechmerchantanalyticsapi.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@AllArgsConstructor
public class TopMerchantResponse {

    @JsonProperty("merchant_id")
    private final String merchantId;

    @JsonProperty("total_volume")
    private final BigDecimal totalVolume;
}
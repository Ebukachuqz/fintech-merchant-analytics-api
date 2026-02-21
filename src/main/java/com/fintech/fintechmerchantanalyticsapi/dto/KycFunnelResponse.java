package com.fintech.fintechmerchantanalyticsapi.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class KycFunnelResponse {

    @JsonProperty("documents_submitted")
    private final Long documentsSubmitted;

    @JsonProperty("verifications_completed")
    private final Long verificationsCompleted;

    @JsonProperty("tier_upgrades")
    private final Long tierUpgrades;
}
package com.fintech.fintechmerchantanalyticsapi.repository.projection;

public interface KycFunnelProjection {
    Long getDocumentsSubmitted();
    Long getVerificationsCompleted();
    Long getTierUpgrades();
}
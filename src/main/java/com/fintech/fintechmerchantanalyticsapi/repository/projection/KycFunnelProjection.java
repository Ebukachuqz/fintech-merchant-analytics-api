package com.fintech.fintechmerchantanalyticsapi.repository.projection;

public interface KycFunnelProjection {
    Integer getDocumentsSubmitted();
    Integer getVerificationsCompleted();
    Integer getTierUpgrades();
}
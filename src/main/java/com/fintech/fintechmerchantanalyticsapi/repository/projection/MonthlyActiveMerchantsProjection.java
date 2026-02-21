package com.fintech.fintechmerchantanalyticsapi.repository.projection;

public interface MonthlyActiveMerchantsProjection {
    String getMonth();
    Long getActiveMerchants();
}

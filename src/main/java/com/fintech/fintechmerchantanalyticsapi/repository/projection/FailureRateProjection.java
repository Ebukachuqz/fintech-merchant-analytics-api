package com.fintech.fintechmerchantanalyticsapi.repository.projection;

import java.math.BigDecimal;

public interface FailureRateProjection {
    String getProduct();
    BigDecimal getFailureRate();
}
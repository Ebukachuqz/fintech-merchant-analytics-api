package com.fintech.fintechmerchantanalyticsapi.repository.projection;

import java.math.BigDecimal;

public interface TopMerchantProjection {
    String getMerchantId();
    BigDecimal getTotalVolume();
}
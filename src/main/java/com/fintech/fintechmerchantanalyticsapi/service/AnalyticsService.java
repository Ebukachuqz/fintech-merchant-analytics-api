package com.fintech.fintechmerchantanalyticsapi.service;

import com.fintech.fintechmerchantanalyticsapi.dto.*;

import java.util.List;
import java.util.Map;

public interface AnalyticsService {

    TopMerchantResponse getTopMerchant();

    Map<String, Long> getMonthlyActiveMerchants();

    Map<String, Long> getProductAdoption();

    KycFunnelResponse getKycFunnel();

    List<FailureRateResponse> getFailureRates();
}
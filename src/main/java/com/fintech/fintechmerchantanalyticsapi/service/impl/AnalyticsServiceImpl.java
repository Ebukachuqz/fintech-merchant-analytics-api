package com.fintech.fintechmerchantanalyticsapi.service.impl;

import com.fintech.fintechmerchantanalyticsapi.dto.*;
import com.fintech.fintechmerchantanalyticsapi.repository.MerchantActivityRepository;
import com.fintech.fintechmerchantanalyticsapi.repository.projection.*;
import com.fintech.fintechmerchantanalyticsapi.service.AnalyticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AnalyticsServiceImpl implements AnalyticsService {

    private final MerchantActivityRepository repository;

    @Override
    public TopMerchantResponse getTopMerchant() {

        TopMerchantProjection projection = repository.findTopMerchant();

        if (projection == null) {
            return null;
        }

        BigDecimal volume = projection.getTotalVolume() == null
                ? BigDecimal.ZERO
                : projection.getTotalVolume().setScale(2, RoundingMode.HALF_UP);

        return new TopMerchantResponse(
                projection.getMerchantId(),
                volume
        );
    }

    @Override
    public Map<String, Long> getMonthlyActiveMerchants() {

        List<MonthlyActiveMerchantsProjection> results =
                repository.findMonthlyActiveMerchants();

        Map<String, Long> response = new LinkedHashMap<>();

        for (MonthlyActiveMerchantsProjection row : results) {
            response.put(row.getMonth(), row.getActiveMerchants());
        }

        return response;
    }

    @Override
    public Map<String, Long> getProductAdoption() {

        List<ProductAdoptionProjection> results =
                repository.findProductAdoption();

        Map<String, Long> response = new LinkedHashMap<>();

        for (ProductAdoptionProjection row : results) {
            response.put(row.getProduct(), row.getMerchantCount());
        }

        return response;
    }

    @Override
    public KycFunnelResponse getKycFunnel() {

        KycFunnelProjection projection = repository.findKycFunnel();

        return new KycFunnelResponse(
                Optional.ofNullable(projection.getDocumentsSubmitted()).orElse(0L),
                Optional.ofNullable(projection.getVerificationsCompleted()).orElse(0L),
                Optional.ofNullable(projection.getTierUpgrades()).orElse(0L)
        );
    }

    @Override
    public List<FailureRateResponse> getFailureRates() {

        List<FailureRateProjection> results =
                repository.findFailureRates();

        List<FailureRateResponse> response = new ArrayList<>();

        for (FailureRateProjection row : results) {

            BigDecimal rate = row.getFailureRate() == null
                    ? BigDecimal.ZERO
                    : row.getFailureRate().setScale(1, RoundingMode.HALF_UP);

            response.add(
                    new FailureRateResponse(
                            row.getProduct(),
                            rate
                    )
            );
        }

        return response;
    }
}
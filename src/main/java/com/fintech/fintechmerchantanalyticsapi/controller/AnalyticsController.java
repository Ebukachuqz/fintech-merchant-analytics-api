package com.fintech.fintechmerchantanalyticsapi.controller;

import com.fintech.fintechmerchantanalyticsapi.dto.*;
import com.fintech.fintechmerchantanalyticsapi.service.AnalyticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/analytics")
@RequiredArgsConstructor
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    @GetMapping("/top-merchant")
    public ResponseEntity<TopMerchantResponse> getTopMerchant() {

        TopMerchantResponse response = analyticsService.getTopMerchant();

        if (response == null) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.ok(response);
    }

    @GetMapping("/monthly-active-merchants")
    public ResponseEntity<Map<String, Long>> getMonthlyActiveMerchants() {
        return ResponseEntity.ok(
                analyticsService.getMonthlyActiveMerchants()
        );
    }

    @GetMapping("/product-adoption")
    public ResponseEntity<Map<String, Long>> getProductAdoption() {
        return ResponseEntity.ok(
                analyticsService.getProductAdoption()
        );
    }

    @GetMapping("/kyc-funnel")
    public ResponseEntity<KycFunnelResponse> getKycFunnel() {
        return ResponseEntity.ok(
                analyticsService.getKycFunnel()
        );
    }

    @GetMapping("/failure-rates")
    public ResponseEntity<List<FailureRateResponse>> getFailureRates() {
        return ResponseEntity.ok(
                analyticsService.getFailureRates()
        );
    }
}
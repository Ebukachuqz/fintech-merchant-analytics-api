package com.fintech.fintechmerchantanalyticsapi.repository;

import com.fintech.fintechmerchantanalyticsapi.model.MerchantActivityEntity;
import com.fintech.fintechmerchantanalyticsapi.repository.projection.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface MerchantActivityRepository
        extends JpaRepository<MerchantActivityEntity, UUID> {

    // Top Merchant (Highest total successful amount)
    @Query(value = """
            SELECT merchant_id AS merchantId,
                   SUM(amount) AS totalVolume
            FROM merchant_activity
            WHERE status = 'SUCCESS'
            GROUP BY merchant_id
            ORDER BY totalVolume DESC
            LIMIT 1
            """, nativeQuery = true)
    TopMerchantProjection findTopMerchant();


    // Monthly Active Merchants (>=1 SUCCESS per month)
    @Query(value = """
            SELECT TO_CHAR(event_timestamp, 'YYYY-MM') AS month,
                   COUNT(DISTINCT merchant_id) AS activeMerchants
            FROM merchant_activity
            WHERE status = 'SUCCESS'
            GROUP BY TO_CHAR(event_timestamp, 'YYYY-MM')
            ORDER BY month
            """, nativeQuery = true)
    List<MonthlyActiveMerchantsProjection> findMonthlyActiveMerchants();


    // Product Adoption (Unique merchants per product)
    @Query(value = """
            SELECT product AS product,
                   COUNT(DISTINCT merchant_id) AS merchantCount
            FROM merchant_activity
            GROUP BY product
            ORDER BY merchantCount DESC
            """, nativeQuery = true)
    List<ProductAdoptionProjection> findProductAdoption();


    // KYC Funnel (Single Row Result)
    @Query(value = """
            SELECT
              COUNT(DISTINCT CASE
                  WHEN event_type = 'DOCUMENT_SUBMITTED'
                   AND status = 'SUCCESS'
                  THEN merchant_id END) AS documentsSubmitted,

              COUNT(DISTINCT CASE
                  WHEN event_type = 'VERIFICATION_COMPLETED'
                   AND status = 'SUCCESS'
                  THEN merchant_id END) AS verificationsCompleted,

              COUNT(DISTINCT CASE
                  WHEN event_type = 'TIER_UPGRADE'
                   AND status = 'SUCCESS'
                  THEN merchant_id END) AS tierUpgrades
            FROM merchant_activity
            WHERE product = 'KYC'
            """, nativeQuery = true)
    KycFunnelProjection findKycFunnel();


    // Failure Rates
    // (FAILED / (FAILED + SUCCESS)) * 100
    // Excluding PENDING
    @Query(value = """
            SELECT product AS product,
                   ROUND(
                       SUM(CASE WHEN status = 'FAILED' THEN 1 ELSE 0 END)::decimal
                       /
                       NULLIF(
                           SUM(CASE WHEN status IN ('FAILED','SUCCESS')
                                    THEN 1 ELSE 0 END),
                           0
                       ) * 100,
                   1) AS failureRate
            FROM merchant_activity
            GROUP BY product
            ORDER BY failureRate DESC
            """, nativeQuery = true)
    List<FailureRateProjection> findFailureRates();
}
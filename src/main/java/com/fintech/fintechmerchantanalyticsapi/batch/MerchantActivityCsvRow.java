package com.fintech.fintechmerchantanalyticsapi.batch;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MerchantActivityCsvRow {
    private String eventId;
    private String merchantId;
    private String eventTimestamp;
    private String product;
    private String eventType;
    private String amount;
    private String status;
    private String channel;
    private String region;
    private String merchantTier;
}

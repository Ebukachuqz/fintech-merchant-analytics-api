package com.fintech.fintechmerchantanalyticsapi.batch;

import com.fintech.fintechmerchantanalyticsapi.model.MerchantActivityEntity;
import com.fintech.fintechmerchantanalyticsapi.model.enums.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

@Slf4j
@Component
public class MerchantActivityProcessor
        implements ItemProcessor<MerchantActivityCsvRow, MerchantActivityEntity> {

    @Override
    public MerchantActivityEntity process(@NonNull MerchantActivityCsvRow row) {

        try {
            return MerchantActivityEntity.builder()
                    .eventId(UUID.fromString(trim(row.getEventId())))
                    .merchantId(trim(row.getMerchantId()))
                    .eventTimestamp(LocalDateTime.parse(
                            trim(row.getEventTimestamp()),
                            DateTimeFormatter.ISO_DATE_TIME
                    ))
                    .product(ProductEnum.valueOf(trim(row.getProduct()).toUpperCase()))
                    .eventType(EventTypeEnum.valueOf(trim(row.getEventType()).toUpperCase()))
                    .amount(new BigDecimal(trim(row.getAmount())))
                    .status(StatusEnum.valueOf(trim(row.getStatus()).toUpperCase()))
                    .channel(parseChannel(row.getChannel()))
                    .region(trim(row.getRegion()))
                    .merchantTier(parseMerchantTier(row.getMerchantTier()))
                    .build();

        } catch (Exception e) {
            log.warn("Skipping malformed row. EventId={}, reason={}",
                    row.getEventId(), e.getMessage());
            return null;
        }
    }

    // Helper methods

    private String trim(String value) {
        return value == null ? null : value.trim();
    }

    private ChannelEnum parseChannel(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        return ChannelEnum.valueOf(value.trim().toUpperCase());
    }

    private MerchantTierEnum parseMerchantTier(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        return MerchantTierEnum.valueOf(value.trim().toUpperCase());
    }
}

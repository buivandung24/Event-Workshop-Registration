package com.dung.event_workshop.util;

import com.dung.event_workshop.entity.AddOn;
import com.dung.event_workshop.entity.Session;

import java.math.BigDecimal;
import java.util.List;

public class PriceCalculator {

    // Giá cơ bản của từng track (có thể thay đổi sau)
    private static final BigDecimal TECHNICAL_TRACK_PRICE = new BigDecimal("1500000");
    private static final BigDecimal MANAGEMENT_TRACK_PRICE = new BigDecimal("1200000");

    public static BigDecimal calculateTotal(List<Session> sessions, List<AddOn> addOns, String track) {
        BigDecimal total = BigDecimal.ZERO;

        // Giá track
        if ("TECHNICAL".equals(track)) {
            total = total.add(TECHNICAL_TRACK_PRICE);
        } else if ("MANAGEMENT".equals(track)) {
            total = total.add(MANAGEMENT_TRACK_PRICE);
        }

        // Giá các AddOn
        if (addOns != null) {
            for (AddOn addOn : addOns) {
                total = total.add(addOn.getPrice());
            }
        }

        return total;
    }
}
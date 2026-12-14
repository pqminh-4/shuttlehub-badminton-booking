package com.hutech.badminton.dto;

import java.math.BigDecimal;

public record SlotPriceQuote(BigDecimal unitPrice, String pricingLabel) {
}

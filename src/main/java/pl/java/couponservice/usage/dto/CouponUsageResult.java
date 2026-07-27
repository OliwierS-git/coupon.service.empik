package pl.java.couponservice.usage.dto;

import pl.java.couponservice.usage.CouponUsage;

public record CouponUsageResult(CouponUsage usage, int currentUsagesAfter) {}
package pl.java.couponservice.usage;

import org.mapstruct.Mapper;
import pl.java.couponservice.coupon.Coupon;
import pl.java.couponservice.coupon.dto.Country;
import pl.java.couponservice.usage.dto.CouponUsageRequest;
import pl.java.couponservice.usage.dto.CouponUsageResponse;

@Mapper(componentModel = "spring")
public interface CouponUsageMapper {

    default CouponUsage toEntity(CouponUsageRequest request, Coupon coupon, Country resolvedCountry) {
        return CouponUsage.create(
                coupon,
                request.getUserId(),
                resolvedCountry
        );
    }
    default CouponUsageResponse toResponse(CouponUsage usage, int usagesLeftAfter) {
        return CouponUsageResponse.from(usage, usagesLeftAfter);
    }
}
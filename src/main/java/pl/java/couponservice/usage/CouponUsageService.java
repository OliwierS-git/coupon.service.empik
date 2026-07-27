package pl.java.couponservice.usage;


import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import pl.java.couponservice.coupon.Coupon;
import pl.java.couponservice.coupon.CouponRepository;
import pl.java.couponservice.coupon.common.exception.CountryNotAllowedException;
import pl.java.couponservice.coupon.common.exception.CouponNotFoundException;
import pl.java.couponservice.coupon.dto.Country;
import pl.java.couponservice.geo.GeoLocationClient;
import pl.java.couponservice.usage.dto.CouponUsageRequest;
import pl.java.couponservice.usage.dto.CouponUsageResponse;
import pl.java.couponservice.usage.dto.CouponUsageResult;

@Service
@Slf4j
@RequiredArgsConstructor
public class CouponUsageService {

    private final CouponRepository couponRepository;
    private final GeoLocationClient geoLocationClient;
    private final CouponUsageRegistrar couponUsageRegistrar;

    public CouponUsageResponse useCoupon(String couponCode, CouponUsageRequest request, String requesterIp) {
        String normalizedCode = couponCode.trim().toUpperCase();

        Coupon coupon = couponRepository.findByCode(normalizedCode)
                .orElseThrow(() -> new CouponNotFoundException(normalizedCode));

        Country resolvedCountry = geoLocationClient.resolveCountry(requesterIp);
        if (resolvedCountry != coupon.getCountry()) {
            throw new CountryNotAllowedException(
                    "Coupon " + normalizedCode + " is not available in " + resolvedCountry
            );
        }

        CouponUsageResult result = couponUsageRegistrar.register(request, normalizedCode, coupon, resolvedCountry);

        log.info("Coupon {} used by user {}", normalizedCode, request.getUserId());

        int usagesLeftAfter = coupon.getMaxUsages() - result.currentUsagesAfter();

        return CouponUsageResponse.from(result.usage(), usagesLeftAfter);
    }
}
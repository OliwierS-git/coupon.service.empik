package pl.java.couponservice.usage;

import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import pl.java.couponservice.coupon.Coupon;
import pl.java.couponservice.coupon.CouponRepository;
import pl.java.couponservice.coupon.common.exception.CouponAlreadyUsedException;
import pl.java.couponservice.coupon.common.exception.CouponExhaustedException;
import pl.java.couponservice.coupon.common.exception.CouponNotFoundException;
import pl.java.couponservice.coupon.dto.Country;
import pl.java.couponservice.usage.dto.CouponUsageRequest;
import pl.java.couponservice.usage.dto.CouponUsageResult;

@Component
@RequiredArgsConstructor
public class CouponUsageRegistrar {

    private final CouponRepository couponRepository;
    private final CouponUsageRepository couponUsageRepository;
    private final CouponUsageMapper couponUsageMapper;

    @Transactional
    public CouponUsageResult register(CouponUsageRequest request, String normalizedCode, Coupon coupon, Country resolvedCountry) {
        if (couponUsageRepository.existsByCouponIdAndUserId(coupon.getId(), request.getUserId())) {
            throw new CouponAlreadyUsedException(
                    "User " + request.getUserId() + " already used coupon " + normalizedCode
            );
        }

        int updatedRows = couponRepository.tryIncrementUsage(normalizedCode);
        if (updatedRows == 0) {
            throw new CouponExhaustedException("Coupon " + normalizedCode + " has no usages left");
        }
        Coupon refreshedCoupon = couponRepository.findByCode(normalizedCode)
                .orElseThrow(() -> new CouponNotFoundException(normalizedCode));

        CouponUsage usage = couponUsageMapper.toEntity(request, coupon, resolvedCountry);

        CouponUsage savedUsage;
        try {
            savedUsage = couponUsageRepository.save(usage);
        } catch (DataIntegrityViolationException e) {
            throw new CouponAlreadyUsedException(
                    "User " + request.getUserId() + " already used coupon " + normalizedCode
            );
        }

        return new CouponUsageResult(savedUsage, refreshedCoupon.getCurrentUsages());
    }
}
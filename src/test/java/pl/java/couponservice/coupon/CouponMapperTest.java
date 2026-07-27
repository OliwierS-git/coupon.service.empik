package pl.java.couponservice.coupon;

import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import pl.java.couponservice.coupon.dto.Country;
import pl.java.couponservice.coupon.dto.CouponCreateRequest;
import pl.java.couponservice.coupon.dto.CouponResponse;

import static org.assertj.core.api.Assertions.assertThat;

class CouponMapperTest {

    private final CouponMapper mapper = Mappers.getMapper(CouponMapper.class);

    @Test
    void happyPath_toEntity_normalizesCodeAndMapsFields() {
        var request = new CouponCreateRequest("spring2026", Country.PL, 50);

        Coupon result = mapper.toEntity(request);

        assertThat(result.getCode()).isEqualTo("SPRING2026");
        assertThat(result.getCountry()).isEqualTo(Country.PL);
        assertThat(result.getMaxUsages()).isEqualTo(50);
        assertThat(result.getCurrentUsages()).isZero();
    }

    @Test
    void happyPath_toResponse_calculatesUsagesLeft() {
        Coupon coupon = Coupon.create("SUMMER26", "DE", 10);
        for (int i = 0; i < 3; i++) coupon.incrementUsage();

        CouponResponse response = mapper.toResponse(coupon);

        assertThat(response.usagesLeft()).isEqualTo(7);
    }
}
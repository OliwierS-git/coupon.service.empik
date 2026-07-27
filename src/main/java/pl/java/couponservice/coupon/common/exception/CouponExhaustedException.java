package pl.java.couponservice.coupon.common.exception;

public class CouponExhaustedException extends RuntimeException {
    public CouponExhaustedException(String message) {
        super(message);
    }
}

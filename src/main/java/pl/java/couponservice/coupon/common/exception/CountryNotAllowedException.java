package pl.java.couponservice.coupon.common.exception;

public class CountryNotAllowedException extends RuntimeException {
    public CountryNotAllowedException(String message) {
        super(message);
    }
}
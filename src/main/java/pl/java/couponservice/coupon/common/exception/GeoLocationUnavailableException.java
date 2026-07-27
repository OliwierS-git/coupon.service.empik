package pl.java.couponservice.coupon.common.exception;

public class GeoLocationUnavailableException extends RuntimeException {
    public GeoLocationUnavailableException(String message) {
        super(message);
    }
    public GeoLocationUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }
}
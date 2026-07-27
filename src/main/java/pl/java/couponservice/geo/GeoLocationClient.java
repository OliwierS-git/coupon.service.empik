package pl.java.couponservice.geo;

import pl.java.couponservice.coupon.dto.Country;

public interface GeoLocationClient {
    Country resolveCountry(String ipAddress);
}

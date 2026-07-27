package pl.java.couponservice.coupon.common.web;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Component
public class ClientIpResolver {

    private static final String FORWARDED_FOR_HEADER = "X-Forwarded-For";

    private final Set<String> trustedProxies;

    public ClientIpResolver(@Value("${security.trusted-proxies:}") List<String> trustedProxies) {
        this.trustedProxies = new HashSet<>(trustedProxies);
    }

    public String resolve(HttpServletRequest request) {
        String remoteAddr = request.getRemoteAddr();
        String forwardedFor = request.getHeader(FORWARDED_FOR_HEADER);

        if (trustedProxies.contains(remoteAddr) && forwardedFor != null && !forwardedFor.isBlank()) {
            return forwardedFor.split(",")[0].trim();
        }

        return remoteAddr;
    }
}


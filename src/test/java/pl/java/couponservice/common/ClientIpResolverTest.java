package pl.java.couponservice.common;

import jakarta.servlet.http.HttpServletRequest;

import org.junit.jupiter.api.Test;
import pl.java.couponservice.coupon.common.web.ClientIpResolver;

import java.util.List;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ClientIpResolverTest {
    private final ClientIpResolver resolver = new ClientIpResolver(List.of());

    @Test
    void happyPath_trustedProxy_usesForwardedForHeader() {
        ClientIpResolver resolver = new ClientIpResolver(List.of("10.0.0.5"));
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getRemoteAddr()).thenReturn("10.0.0.5");
        when(request.getHeader("X-Forwarded-For")).thenReturn("1.2.3.4, 5.6.7.8");

        assertThat(resolver.resolve(request)).isEqualTo("1.2.3.4");
    }

    @Test
    void badPath_untrustedSource_ignoresForwardedForHeader() {
        ClientIpResolver resolver = new ClientIpResolver(List.of("10.0.0.5"));
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getRemoteAddr()).thenReturn("203.0.113.99");
        when(request.getHeader("X-Forwarded-For")).thenReturn("1.2.3.4"); // spoofed

        assertThat(resolver.resolve(request)).isEqualTo("203.0.113.99");
    }

    @Test
    void badPath_noTrustedProxiesConfigured_alwaysUsesRemoteAddr() {
        ClientIpResolver resolver = new ClientIpResolver(List.of());
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getRemoteAddr()).thenReturn("10.0.0.1");

        assertThat(resolver.resolve(request)).isEqualTo("10.0.0.1");
    }
}
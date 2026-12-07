package com.mygordienko.brennon.core.common.di;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextImpl;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.web.csrf.DefaultCsrfToken;
import org.springframework.security.web.savedrequest.DefaultSavedRequest;

public class RedisSessionConfigurationTest {

    private final RedisSessionConfiguration configuration = new RedisSessionConfiguration();

    @Test
    @DisplayName("Serializes and deserializes SecurityContext session attribute")
    public void givenSecurityContext_whenRoundTrip_thenPreservesAuthentication() {
        var serializer = configuration.springSessionDefaultRedisSerializer();
        var user = User
                .withUsername("john@mail.com")
                .password("secret")
                .authorities("user:read", "user:write")
                .build();
        var authentication = UsernamePasswordAuthenticationToken.authenticated(
                user, user.getPassword(), user.getAuthorities());
        var securityContext = new SecurityContextImpl(authentication);

        var bytes = serializer.serialize(securityContext);

        assertThat(new String(bytes, StandardCharsets.UTF_8)).contains("@class");

        assertThat(serializer.deserialize(bytes))
                .isInstanceOfSatisfying(SecurityContextImpl.class, deserialized -> {
                    assertThat(deserialized.getAuthentication().getName()).isEqualTo("john@mail.com");
                    assertThat(deserialized.getAuthentication().getAuthorities())
                            .extracting(GrantedAuthority::getAuthority)
                            .containsExactlyInAnyOrder("user:read", "user:write");
                });
    }

    @Test
    @DisplayName("Serializes and deserializes saved request session attribute")
    public void givenSavedRequest_whenRoundTrip_thenPreservesRedirectUrl() {
        var serializer = configuration.springSessionDefaultRedisSerializer();
        var request = new MockHttpServletRequest("GET", "/tickets/my");
        request.setScheme("http");
        request.setServerName("localhost");
        request.setServerPort(8080);
        var savedRequest = new DefaultSavedRequest(request);

        var bytes = serializer.serialize(savedRequest);

        assertThat(new String(bytes, StandardCharsets.UTF_8)).contains("@class");
        assertThat(serializer.deserialize(bytes))
                .isInstanceOfSatisfying(DefaultSavedRequest.class, deserialized -> assertThat(
                        deserialized.getRedirectUrl()).isEqualTo("http://localhost:8080/tickets/my"));
    }

    @Test
    @DisplayName("Serializes and deserializes CSRF token session attribute")
    public void givenCsrfToken_whenRoundTrip_thenPreservesToken() {
        var serializer = configuration.springSessionDefaultRedisSerializer();
        var csrfToken = new DefaultCsrfToken("X-CSRF-TOKEN", "_csrf", "token-value");

        var bytes = serializer.serialize(csrfToken);

        assertThat(new String(bytes, StandardCharsets.UTF_8)).contains("@class");
        assertThat(serializer.deserialize(bytes)).isInstanceOf(DefaultCsrfToken.class);
    }
}

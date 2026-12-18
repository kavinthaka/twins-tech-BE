package com.twinstech.ecom.configuration;

import org.springframework.http.HttpMethod;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import org.springframework.security.web.util.matcher.OrRequestMatcher;
import org.springframework.security.web.util.matcher.RequestMatcher;

public class AuthSecurityPaths {
    public static final RequestMatcher PUBLIC = new OrRequestMatcher(
            PathPatternRequestMatcher.withDefaults().matcher(HttpMethod.OPTIONS, "/**"),
            PathPatternRequestMatcher.withDefaults().matcher(HttpMethod.POST, "/auth/user-login"),
            PathPatternRequestMatcher.withDefaults().matcher(HttpMethod.POST, "/auth/user-login-2fa/**"),
            PathPatternRequestMatcher.withDefaults().matcher(HttpMethod.POST, "/auth/refresh-token"),
            PathPatternRequestMatcher.withDefaults().matcher(HttpMethod.GET, "/api/products/*/images"),
            PathPatternRequestMatcher.withDefaults().matcher(HttpMethod.GET, "/v3/api-docs/**"),
            PathPatternRequestMatcher.withDefaults().matcher(HttpMethod.GET, "/swagger-ui/**"),
            PathPatternRequestMatcher.withDefaults().matcher(HttpMethod.GET, "/swagger-ui.html"));
    public static final RequestMatcher INTERNAL_SERVICE =
            PathPatternRequestMatcher.withDefaults().matcher("/internal/**");

    /** Prevents construction of this shared matcher holder. */
    private AuthSecurityPaths() { }
}

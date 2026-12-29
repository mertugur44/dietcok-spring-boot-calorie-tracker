package com.calorie.tracker.security;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.authentication.WebAuthenticationDetails;
import org.springframework.stereotype.Component;

import java.time.Clock;

/** Checks passwords for both the login form and the API, and limits failed attempts. */
@Component
public class LimitedAuthenticationProvider extends DaoAuthenticationProvider {

    private final LoginAttemptLimiter limiter = new LoginAttemptLimiter(Clock.systemUTC());

    public LimitedAuthenticationProvider(UserDetailsService userDetailsService, PasswordEncoder passwordEncoder) {
        super(userDetailsService);
        setPasswordEncoder(passwordEncoder);
    }

    @Override
    public Authentication authenticate(Authentication authentication) {
        String address = authentication.getDetails() instanceof WebAuthenticationDetails details
                ? details.getRemoteAddress() : "unknown";
        if (limiter.isBlocked(address)) {
            throw new LockedException("Too many failed logins from this address");
        }

        try {
            return super.authenticate(authentication);
        } catch (BadCredentialsException ex) {
            limiter.recordFailure(address);
            throw ex;
        }
    }
}

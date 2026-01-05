package com.ginotamaca.projects.expensetracker.user;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * Extracts the current user's ID from the SecurityContext.
 */
@Component
public class UserExtractor {

    public Optional<String> extractUserId() {
        return Optional.ofNullable(SecurityContextHolder.getContext().getAuthentication())
                .filter(Authentication::isAuthenticated)
                .map(Authentication::getPrincipal)
                .filter(principal -> principal instanceof AuthenticatedUser)
                .map(principal -> ((AuthenticatedUser) principal).getUserId());
    }

}


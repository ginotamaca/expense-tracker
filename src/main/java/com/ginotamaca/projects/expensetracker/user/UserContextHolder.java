package com.ginotamaca.projects.expensetracker.user;

import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.RequestScope;

import java.util.Optional;

/**
 * Request-scoped component that holds the current user's ID.
 * Used to centralize user context for repository/service operations.
 */
@Component
@RequestScope
public class UserContextHolder {

    private String userId;

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public Optional<String> getUserId() {
        return Optional.ofNullable(userId);
    }

    public String requireUserId() {
        return getUserId().orElseThrow(() -> new IllegalStateException("User context not set"));
    }

    public void clear() {
        userId = null;
    }

}


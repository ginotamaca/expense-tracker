package com.ginotamaca.projects.expensetracker.user;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class UserContextHolderTest {

    @Test
    void getUserId_whenNotSet_shouldReturnEmpty() {
        UserContextHolder holder = new UserContextHolder();

        assertThat(holder.getUserId()).isEmpty();
    }

    @Test
    void getUserId_whenSet_shouldReturnValue() {
        UserContextHolder holder = new UserContextHolder();
        holder.setUserId("user-123");

        assertThat(holder.getUserId()).contains("user-123");
    }

    @Test
    void requireUserId_whenNotSet_shouldThrowException() {
        UserContextHolder holder = new UserContextHolder();

        assertThatThrownBy(holder::requireUserId)
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("User context not set");
    }

    @Test
    void clear_shouldRemoveUserId() {
        UserContextHolder holder = new UserContextHolder();
        holder.setUserId("user-123");
        holder.clear();

        assertThat(holder.getUserId()).isEmpty();
    }
}


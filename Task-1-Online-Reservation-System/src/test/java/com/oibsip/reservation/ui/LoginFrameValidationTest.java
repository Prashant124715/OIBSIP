package com.oibsip.reservation.ui;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class LoginFrameValidationTest {

    @Test
    void rejectsEmptyUsername() {
        assertEquals("Please enter your username.", LoginFrame.validationMessage("", "password".toCharArray()));
    }

    @Test
    void rejectsEmptyPassword() {
        assertEquals("Please enter your password.", LoginFrame.validationMessage("user", new char[0]));
    }

    @Test
    void acceptsNonEmptyCredentialsForAuthentication() {
        assertNull(LoginFrame.validationMessage("user", "password".toCharArray()));
    }
}

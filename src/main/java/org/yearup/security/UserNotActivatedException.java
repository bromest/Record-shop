package org.yearup.security;

import org.springframework.security.core.AuthenticationException;

/**
 * Exception thrown when an authentication attempt is made for an unactivated user account.
 */
public class UserNotActivatedException extends AuthenticationException {

    private static final long serialVersionUID = -1126699074574529145L;

    public UserNotActivatedException(String message) {
        super(message);
    }
}

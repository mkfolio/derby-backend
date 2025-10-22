package iosolution.com.derby.handler;

import lombok.Getter;
import org.springframework.http.HttpStatus;

public enum BusinessErrorCodes {

    NO_CODE(0, HttpStatus.NOT_IMPLEMENTED, "No code"),
    INCORRECT_CURRENT_PASSWORD(300, HttpStatus.BAD_REQUEST, "Current password is incorrect"),
    NEW_PASSWORD_DOES_NOT_MATCH(300, HttpStatus.BAD_REQUEST, "New password does not match"),
    ACCOUNT_DISABLED(303,HttpStatus.FORBIDDEN,"User Account is Disabled"),
    BAD_CREDENTIALS(304, HttpStatus.FORBIDDEN, "User account is disabled"),
    ACCOUNT_LOCKED(302, HttpStatus.FORBIDDEN,"User account is locked")
    ;

    @Getter
    private final int code;
    @Getter
    private final String description;
    @Getter
    private final HttpStatus httpStatus;

    BusinessErrorCodes(int code, HttpStatus httpStatus, String description) {
        this.code = code;
        this.description = description;
        this.httpStatus = httpStatus;
    }
}

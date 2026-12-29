package com.calorie.tracker.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/** Breaks a business rule. Web pages that do not handle it themselves answer with the 400 error page. */
@ResponseStatus(HttpStatus.BAD_REQUEST)
public class InvalidInputException extends IllegalArgumentException {

    public InvalidInputException(String message) {
        super(message);
    }
}

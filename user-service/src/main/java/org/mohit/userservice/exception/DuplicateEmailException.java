package org.mohit.userservice.exception;

public class DuplicateEmailException extends RuntimeException {

    public DuplicateEmailException(String mssg) {

        super(mssg);
    }
}
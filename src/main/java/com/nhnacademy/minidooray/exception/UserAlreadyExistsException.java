package com.nhnacademy.minidooray.exception;

public class UserAlreadyExistsException extends RuntimeException {
    public UserAlreadyExistsException(String message) {
        super(String.format("이미 존재하는 정보입니다.: %s", message));
    }
}

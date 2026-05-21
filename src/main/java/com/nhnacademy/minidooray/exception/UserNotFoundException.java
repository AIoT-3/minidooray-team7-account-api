package com.nhnacademy.minidooray.exception;

public class UserNotFoundException extends RuntimeException {
    public UserNotFoundException(String userId) {
        super(String.format("존재하지 않는 사용자 정보: %s", userId));
    }
}

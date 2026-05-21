package com.nhnacademy.minidooray.service;

import com.nhnacademy.minidooray.dto.UserDto;
import com.nhnacademy.minidooray.entity.UserStatus;

import java.util.List;

public interface UserService {
    // 회원가입
    UserDto.Response register(UserDto.RegisterRequest request);

    //단건 조회 - userId
    UserDto.Response getUser(String userId);

    //단건 조회 - Id
    UserDto.Response getUserById(long id);

    //단건 조회 - email
    UserDto.Response getUserByEmail(String email);

    //전체 조회
    List<UserDto.Response> getUsers();

    //상태 변경
    UserDto.Response updateStatus(String userId, UserStatus status);

    //로그인 검증
    UserDto.Response login(UserDto.LoginRequest request);
}

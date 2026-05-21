package com.nhnacademy.minidooray.controller;

import com.nhnacademy.minidooray.dto.UserDto;
import com.nhnacademy.minidooray.entity.UserStatus;
import com.nhnacademy.minidooray.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/users")
public class UserController { // http://localhost:8081/swagger-ui/index.html

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    //회원가입
    @PostMapping
    public ResponseEntity<UserDto.Response> register(@Validated @RequestBody UserDto.RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(userService.register(request));
    }

    //단건 조회 - userId
    @GetMapping("/{user-id}")
    public ResponseEntity<UserDto.Response> getUser(@PathVariable("user-id") String userId) {
        return ResponseEntity.ok(userService.getUser(userId));
    }

    //단건 조회 - id
    @GetMapping("/pk/{id}")
    public ResponseEntity<UserDto.Response> getUserById(@PathVariable long id) {
        return ResponseEntity.ok(userService.getUserById(id));
    }

    //단건 조회 - email
    @GetMapping("/email/{email}")
    public ResponseEntity<UserDto.Response> getUserByEmail(@PathVariable String email) {
        return ResponseEntity.ok(userService.getUserByEmail(email));
    }

    //전체 조회
    @GetMapping
    public ResponseEntity<List<UserDto.Response>> getUsers() {
        return ResponseEntity.ok(userService.getUsers());
    }

    //상태 변경
    @PutMapping("/{user-id}/status") // 그냥 status면 모호함
    public ResponseEntity<UserDto.Response> updateStatus(
            @PathVariable("user-id") String userId,
            @RequestParam UserStatus status) {
        return ResponseEntity.ok(userService.updateStatus(userId, status));
    }

    //로그인 검증
    @PostMapping("/login") // 인증쪽으로는 따로 만들어도 좋을거 같다
    public ResponseEntity<UserDto.Response> login(@Valid @RequestBody UserDto.LoginRequest request) {
        return ResponseEntity.ok(userService.login(request));
    }


}

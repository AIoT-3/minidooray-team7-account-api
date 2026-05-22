package com.nhnacademy.minidooray.controller;

import com.nhnacademy.minidooray.dto.UserDto;
import com.nhnacademy.minidooray.entity.UserStatus;
import com.nhnacademy.minidooray.exception.UserAlreadyExistsException;
import com.nhnacademy.minidooray.exception.UserNotFoundException;
import com.nhnacademy.minidooray.service.UserService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestTemplate;
import org.springframework.http.MediaType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UserController.class)
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    @Autowired
    private ObjectMapper objectMapper;

    private UserDto.Response makeResponse() {
        return new UserDto.Response(1L, "testuser", "test@test.com",
                UserStatus.ACTIVATE, LocalDateTime.now());
    }

    @Test
    @DisplayName("회원가입 성공 - 201")
    void register_success() throws Exception {
        UserDto.RegisterRequest request =
                new UserDto.RegisterRequest("testuser", "test@test.com", "password123");

        given(userService.register(any())).willReturn(makeResponse());

        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.userId").value("testuser"))
                .andExpect(jsonPath("$.email").value("test@test.com"));
    }

    @Test
    @DisplayName("userId 단건 조회 성공 - 200")
    void getUser_success() throws Exception {
        given(userService.getUser("testuser")).willReturn(makeResponse());

        mockMvc.perform(get("/users/{user-id}", "testuser"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").value("testuser"));
    }

    @Test
    @DisplayName("userId 단건 조회 실패 - 404")
    void getUser_notFound() throws Exception {
        given(userService.getUser("unknown"))
                .willThrow(new UserNotFoundException("none"));

        mockMvc.perform(get("/users/{user-id}", "unknown"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message")
                        .value("존재하지 않는 사용자 정보: none"));
    }

    @Test
    @DisplayName("전체 조회 성공 - 200")
    void getUsers_success() throws Exception {
        given(userService.getUsers()).willReturn(List.of(makeResponse()));

        mockMvc.perform(get("/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].userId").value("testuser"));
    }

    @Test
    @DisplayName("상태 변경 성공 - 200")
    void updateStatus_success() throws Exception {
        given(userService.updateStatus(anyString(), any()))
                .willReturn(new UserDto.Response(1L, "testuser", "test@test.com",
                        UserStatus.DORMANT, LocalDateTime.now()));

        mockMvc.perform(put("/users/{user-id}/status", "testuser")
                        .param("status", "DORMANT"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DORMANT"));
    }

    @Test
    @DisplayName("로그인 성공 - 200")
    void login_success() throws Exception {
        UserDto.LoginRequest request = new UserDto.LoginRequest("testuser", "password123");

        given(userService.login(any())).willReturn(makeResponse());

        mockMvc.perform(post("/users/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").value("testuser"));
    }

    @Test
    @DisplayName("email 단건 조회 성공 - 200")
    void getUserByEmail_success() throws Exception {
        given(userService.getUserByEmail("test@test.com")).willReturn(makeResponse());

        mockMvc.perform(get("/users/email/{email}", "test@test.com"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("test@test.com"));
    }

    @Test
    @DisplayName("email 단건 조회 실패 - 404")
    void getUserByEmail_fail() throws Exception {
        given(userService.getUserByEmail("none@none.com"))
                .willThrow(new UserNotFoundException("none@none.com"));

        mockMvc.perform(get("/users/email/{email}", "none@none.com"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message")
                        .value("존재하지 않는 사용자 정보: none@none.com"));


    }

    @Test
    @DisplayName("id 단건 조회 성공 - 200")
    void getUserById_success() throws Exception {
        given(userService.getUserById(1L)).willReturn(makeResponse());

        mockMvc.perform(get("/users/pk/{id}", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L));
    }

    @Test
    @DisplayName("id 단건 조회 실패 - 404")
    void getUserById() throws Exception {
        given(userService.getUserById(999L)).willThrow(
                new UserNotFoundException(String.valueOf(999L)));

        mockMvc.perform(get("/users/pk/{id}", 999L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message")
                        .value("존재하지 않는 사용자 정보: 999"));
    }

    @Test
    @DisplayName("회원가입 실패 - 중복 사용자 - 409")
    void register_fail_duplicateUser() throws Exception {
        UserDto.RegisterRequest request =
                new UserDto.RegisterRequest("testuser", "test@test.com", "password123");

        given(userService.register(any()))
                .willThrow(new UserAlreadyExistsException("testuser"));

        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    @DisplayName("회원가입 실패 - 유효성 검증 실패 - 400")
    void register_fail_invalidInput() throws Exception {
        UserDto.RegisterRequest request =
                new UserDto.RegisterRequest("", "test@test.com", "password123");

        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    @DisplayName("로그인 실패 - 비밀번호 불일치 - 401")
    void login_fail_wrongPassword() throws Exception {
        UserDto.LoginRequest request = new UserDto.LoginRequest("testuser", "wrongPassword");

        given(userService.login(any()))
                .willThrow(new IllegalArgumentException("비밀번호가 틀림"));

        mockMvc.perform(post("/users/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    @DisplayName("상태 변경 실패 - 존재하지 않는 사용자 - 404")
    void updateStatus_fail_notFound() throws Exception {
        given(userService.updateStatus(anyString(), any()))
                .willThrow(new UserNotFoundException("unknown"));

        mockMvc.perform(put("/users/{user-id}/status", "unknown")
                        .param("status", "DORMANT"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    @DisplayName("서버 내부 오류 - 500")
    void handleException_internalServerError() throws Exception {
        given(userService.getUsers())
                .willThrow(new RuntimeException("예상치 못한 오류"));

        mockMvc.perform(get("/users"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500));
    }
}
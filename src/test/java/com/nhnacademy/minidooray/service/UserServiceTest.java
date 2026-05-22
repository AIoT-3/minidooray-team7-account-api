package com.nhnacademy.minidooray.service;

import com.nhnacademy.minidooray.dto.UserDto;
import com.nhnacademy.minidooray.entity.User;
import com.nhnacademy.minidooray.entity.UserStatus;
import com.nhnacademy.minidooray.exception.UserAlreadyExistsException;
import com.nhnacademy.minidooray.exception.UserNotFoundException;
import com.nhnacademy.minidooray.repository.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @InjectMocks
    private UserServiceImpl userService;

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    private User makeUser() {
        return User.builder()
                .userId("testUser")
                .email("test@test.com")
                .password("encodedPassword")
                .status(UserStatus.ACTIVATE)
                .build();
    }

    @Test
    @DisplayName("회원가입 성공")
    void register_success() {
        UserDto.RegisterRequest request = new UserDto.RegisterRequest(
                "testUser", "test@test.com", "password123"
                );
        given(userRepository.existsByUserId("testUser")).willReturn(false);
        given(userRepository.existsByEmail("test@test.com")).willReturn(false);
        given(passwordEncoder.encode(anyString())).willReturn("encodedPassword");
        given(userRepository.save(any(User.class))).willReturn(makeUser());

        UserDto.Response response = userService.register(request);

        assertThat(response.userId()).isEqualTo("testUser");
        assertThat(response.email()).isEqualTo("test@test.com");
        assertThat(response.status()).isEqualTo(UserStatus.ACTIVATE);
    }

    @Test
    @DisplayName("회원가입 실패 - 아이디 중복")
    void register_fail_duplicateUserId() {
        UserDto.RegisterRequest request = new UserDto.RegisterRequest(
                "testUser","test@test.com", "password123"
        );
        given(userRepository.existsByUserId("testUser")).willReturn(true);

        assertThatThrownBy(() -> userService.register(request))
                .isInstanceOf(UserAlreadyExistsException.class);
    }

    @Test
    @DisplayName("회원가입 실패 - 이메일 중복")
    void register_fail_duplicateEmail() {
        UserDto.RegisterRequest request = new UserDto.RegisterRequest(
                "testUser", "test@test.com", "password123"
        );
        given(userRepository.existsByUserId("testUser")).willReturn(false);
        given(userRepository.existsByEmail("test@test.com")).willReturn(true);

        assertThatThrownBy(() -> userService.register(request))
                .isInstanceOf(UserAlreadyExistsException.class);
    }

    @Test
    @DisplayName("단건 조회 성공 - getUser")
    void getUser_success() {
        given(userRepository.findByUserId("testUser")).willReturn(Optional.of(makeUser()));

        UserDto.Response response = userService.getUser("testUser");

        assertThat(response.userId()).isEqualTo("testUser");
    }

    @Test
    @DisplayName("단건 조회 실패 - 존재하지 않는 사용자 - getUser")
    void getUser_fail_notFound() {
        given(userRepository.findByUserId("unknown")).willReturn(Optional.empty());

        assertThatThrownBy(() -> userService.getUser("unknown"))
                .isInstanceOf(UserNotFoundException.class);
    }

    @Test
    @DisplayName("전체 조회 성공")
    void getUsers_success() {
        given(userRepository.findAll()).willReturn(List.of(makeUser()));

        List<UserDto.Response> responses = userService.getUsers();

        assertThat(responses).hasSize(1);
    }

    @Test
    @DisplayName("상태 변경 성공")
    void updateStatus_success() {
        given(userRepository.findByUserId("testUser")).willReturn(Optional.of(makeUser()));

        UserDto.Response response = userService.updateStatus("testUser", UserStatus.DORMANT);

        assertThat(response.status()).isEqualTo(UserStatus.DORMANT);
    }

    @Test
    @DisplayName("로그인 성공")
    void login_success() {
        UserDto.LoginRequest request = new UserDto.LoginRequest("testUser", "password123");

        given(userRepository.findByUserId("testUser")).willReturn(Optional.of(makeUser()));
        given(passwordEncoder.matches("password123", "encodedPassword")).willReturn(true);

        UserDto.Response response = userService.login(request);

        assertThat(response.userId()).isEqualTo("testUser");
    }

    @Test
    @DisplayName("로그인 실패 - 비밀번호 불일치")
    void login_fail_wrongPassword() {
        UserDto.LoginRequest request = new UserDto.LoginRequest("testUser", "wrongPassword");

        given(userRepository.findByUserId("testUser")).willReturn(Optional.of(makeUser()));
        given(passwordEncoder.matches("wrongPassword", "encodedPassword")).willReturn(false);

        assertThatThrownBy(() -> userService.login(request))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("로그인 실패 - 존재하지 않는 사용자")
    void login_fail_notFound() {
        UserDto.LoginRequest request = new UserDto.LoginRequest("unknown", "password123");

        given(userRepository.findByUserId("unknown")).willReturn(Optional.empty());

        assertThatThrownBy(() -> userService.login(request))
                .isInstanceOf(UserNotFoundException.class);
    }

    @Test
    @DisplayName("id로 단건 조회 성공")
    void getUserById_success() {
        given(userRepository.findById(1L)).willReturn(Optional.of(makeUser()));

        UserDto.Response response = userService.getUserById(1L);

        assertThat(response.userId()).isEqualTo("testUser");
    }

    @Test
    @DisplayName("id로 단건 조회 실패 - 존재하지 않는 사용자")
    void getUserById_fail_notFound() {
        given(userRepository.findById(999L)).willReturn(Optional.empty());

        assertThatThrownBy(() -> userService.getUserById(999L))
                .isInstanceOf(UserNotFoundException.class);
    }

    @Test
    @DisplayName("email로 단건 조회 성공")
    void getUserByEmail_success() {
        given(userRepository.findByEmail("test@test.com")).willReturn(Optional.of(makeUser()));

        UserDto.Response response = userService.getUserByEmail("test@test.com");

        assertThat(response.email()).isEqualTo("test@test.com");
    }

    @Test
    @DisplayName("email로 단건 조회 실패 - 존재하지 않는 사용자")
    void getUserByEmail_fail_notFound() {
        given(userRepository.findByEmail("unknown@test.com")).willReturn(Optional.empty());

        assertThatThrownBy(() -> userService.getUserByEmail("unknown@test.com"))
                .isInstanceOf(UserNotFoundException.class);
    }

    @Test
    @DisplayName("상태 변경 실패 - 존재하지 않는 사용자")
    void updateStatus_fail_notFound() {
        given(userRepository.findByUserId("unknown")).willReturn(Optional.empty());

        assertThatThrownBy(() -> userService.updateStatus("unknown", UserStatus.DORMANT))
                .isInstanceOf(UserNotFoundException.class);
    }
}

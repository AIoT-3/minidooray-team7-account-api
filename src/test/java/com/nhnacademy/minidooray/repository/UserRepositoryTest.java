package com.nhnacademy.minidooray.repository;

import com.nhnacademy.minidooray.entity.User;
import com.nhnacademy.minidooray.entity.UserStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    @BeforeEach
    void setUp() {
        User user = User.builder()
                .userId("testUser")
                .email("test@test.com")
                .password("encodedPassword")
                .status(UserStatus.ACTIVATE)
                .build();
        userRepository.save(user);
    }

    @Test
    @DisplayName("userId로 사용자 조회 성공")
    void findByUserId_success() {
        Optional<User> result = userRepository.findByUserId("testUser");
        assertThat(result).isPresent();
        assertThat(result.get().getUserId()).isEqualTo("testUser");
    }

    @Test
    @DisplayName("email로 사용자 조회 성공")
    void findByEmail_success() {
        Optional<User> result = userRepository.findByEmail("test@test.com");
        assertThat(result).isPresent();
        assertThat(result.get().getEmail()).isEqualTo("test@test.com");
    }

    @Test
    @DisplayName("userId 존재 여부 확인 - 존재함")
    void existsByUserId_true() {
        assertThat(userRepository.existsByUserId("testUser")).isTrue();
    }

    @Test
    @DisplayName("userId 존재 여부 확인 - 존재하지 않음")
    void existsByUserId_false() {
        assertThat(userRepository.existsByUserId("unknown")).isFalse();
    }

    @Test
    @DisplayName("email 존재 여부 확인 - 존재함")
    void existsByEmail_true() {
        assertThat(userRepository.existsByEmail("test@test.com")).isTrue();
    }

}

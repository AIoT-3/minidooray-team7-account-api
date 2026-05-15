package com.nhnacademy.minidooray.service;

import com.nhnacademy.minidooray.dto.UserDto;
import com.nhnacademy.minidooray.entity.User;
import com.nhnacademy.minidooray.entity.UserStatus;
import com.nhnacademy.minidooray.exception.UserAlreadyExistsException;
import com.nhnacademy.minidooray.exception.UserNotFoundException;
import com.nhnacademy.minidooray.repository.UserRepository;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public UserDto.Response register(UserDto.RegisterRequest request) {
        if (userRepository.existsByUserId(request.userId())) {
            throw new UserAlreadyExistsException("이미 존재하는 아이디: " + request.userId());
        }
        if (userRepository.existsByEmail(request.email())) {
            throw new UserAlreadyExistsException("이미 존재하는 이메일: " + request.email());
        }

        User user = User.builder()
                .userId(request.userId())
                .email(request.email())
                .password(passwordEncoder.encode(request.password()))
                .status(UserStatus.ACTIVATE)
                .build();

        User saved = userRepository.save(user);
        return toResponse(saved);
    }

    @Override
    public UserDto.Response getUser(String userId) {
        User user = userRepository.findByUserId(userId)
                .orElseThrow(() -> new UserNotFoundException("존재하지 않는 사용자: " + userId));
        return toResponse(user);
    }

    @Override
    public List<UserDto.Response> getUsers() {
        return userRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    public UserDto.Response updateStatus(String userId, UserStatus status) {
        User user = userRepository.findByUserId(userId)
                .orElseThrow(() -> new UserNotFoundException("존재하지 않는 사용자: " + userId));
        user.changeStatus(status);
        return toResponse(user);
    }

    @Override
    public UserDto.Response login(UserDto.LoginRequest request) {
        User user = userRepository.findByUserId(request.userId())
                .orElseThrow(() -> new UserNotFoundException("존재하지 않는 사용자"));

        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new IllegalArgumentException("비밀번호가 틀림");
        }

        return toResponse(user);
    }

    //Entity -> DTO
    private UserDto.Response toResponse(User user) {
        return new UserDto.Response(
                user.getId(),
                user.getUserId(),
                user.getEmail(),
                user.getStatus(),
                user.getCreatedAt()
        );
    }
}

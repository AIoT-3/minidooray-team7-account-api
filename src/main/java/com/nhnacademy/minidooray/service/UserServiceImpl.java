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
        if (userRepository.existsByUserId(request.userId())) { // exception 안에서 문자열, format쓰기
            throw new UserAlreadyExistsException(request.userId());
        }
        if (userRepository.existsByEmail(request.email())) {
            throw new UserAlreadyExistsException(request.email());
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
                .orElseThrow(() -> new UserNotFoundException(userId));
        return toResponse(user);
    }

    @Override
    public UserDto.Response getUserById(long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(String.valueOf(id)));
        return toResponse(user);
    }

    @Override
    public UserDto.Response getUserByEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException(email));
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
    @Transactional
    public UserDto.Response updateStatus(String userId, UserStatus status) {
        User user = userRepository.findByUserId(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));
        user.changeStatus(status);
        return toResponse(user);
    }

    @Override
    public UserDto.Response login(UserDto.LoginRequest request) {
        User user = userRepository.findByUserId(request.userId())
                .orElseThrow(() -> new UserNotFoundException(request.userId()));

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

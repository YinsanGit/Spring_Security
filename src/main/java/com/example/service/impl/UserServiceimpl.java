package com.example.service.impl;

import com.example.Constant.Constant;
import com.example.dto.ResponseErrorTemplate;
import com.example.dto.UserRequest;
import com.example.dto.UserResponse;
import com.example.exception.CustomMessageExeception;
import com.example.model.Role;
import com.example.model.User;
import com.example.repository.roleRepository;
import com.example.repository.userRepository;
import com.example.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Slf4j
@RequiredArgsConstructor
public class UserServiceimpl implements UserService {

    private final userRepository userRepository;

    private final roleRepository roleRepository;

    @Override
    public ResponseErrorTemplate create(UserRequest userRequest) {
        // Validation request user
        this.userRequestValidation(userRequest);

        List<Role> roles = roleRepository.findAllByNameIn(userRequest.roles());

        User user = new User().builder()
                .username(userRequest.username())
                .password(userRequest.password())
                .email(userRequest.email())
                .fullName(userRequest.fullName())
                .roles(roles)
                .attempt(0)
                .status(Constant.ACT)
                .created(LocalDateTime.now())
                .build();
        userRepository.save(user);
        return userMapper(user);
    }

    @Override
    public ResponseErrorTemplate findById(Long id) {
        Optional<User> userOptional = userRepository.findById(id);
        var msg = String.format("User with id %s is not exist", id);
        return userOptional.map(this::userMapper)
                .orElse(new ResponseErrorTemplate(
                        msg,
                        String.valueOf(HttpStatus.NOT_FOUND.value()),
                        null));

    }

    @Override
    public ResponseErrorTemplate findByUsername(String username) {
        Optional<User> userOptional = userRepository.findAllByUsernameAndStatus(username, Constant.ACT);
        var msg = String.format("Username with id %s is not exist", username);
        return userOptional.map(this::userMapper)
                .orElse(new ResponseErrorTemplate(
                        msg,
                        String.valueOf(HttpStatus.NOT_FOUND.value()),
                        null));

    }

    private ResponseErrorTemplate userMapper(User user) {
        UserResponse userResponse = new UserResponse(
                user.getUsername(),
                user.getPassword(),
                user.getEmail(),
                user.getFullName(),
                user.getRoles().stream().map(Role::getName).toList(),
                user.getStatus(),
                user.getAttempt(),
                user.getCreated(),
                user.getUpdated()
        );
        return new ResponseErrorTemplate(Constant.SUC_SMG,Constant.SUC_CODE,userResponse);
    }

    public void userRequestValidation(UserRequest userRequest) {
        if (ObjectUtils.isEmpty(userRequest.password())) {
            log.warn("password must be not null or blank");
            throw new CustomMessageExeception(
                    "password must be not null or blank.",
                    String.valueOf(HttpStatus.BAD_REQUEST.value())
            );
        }
        // todo: validation email and username duplicate
        Optional<User> user = userRepository.findAllByUsernameOrEmail(userRequest.username(), userRequest.email());
        if (user.isPresent()) {
            log.warn("username or email can't be duplicate.");
            throw new CustomMessageExeception(
                    "username or email can't be duplicate.",
                    String.valueOf(HttpStatus.BAD_REQUEST.value())
            );
        }
        // Todo: role validation
        // get only name from role
        List<String> roles = roleRepository.findAll().stream().map(Role::getName).toList();
        for (var role : userRequest.roles()) {
            if (!roles.contains(role)) {
                log.warn("role {} is not exist", role);
                throw new CustomMessageExeception(
                        "Role is invalid",
                        String.valueOf(HttpStatus.BAD_REQUEST.value())
                );
            }
        }

    }
}

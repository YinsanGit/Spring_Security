package com.example.service;

import com.example.dto.ResponseErrorTemplate;
import com.example.dto.UserRequest;
import com.example.dto.UserResponse;
import org.springframework.stereotype.Service;

@Service
public interface UserService {
    ResponseErrorTemplate create(UserRequest userRequest);

    ResponseErrorTemplate findById(Long id);

    ResponseErrorTemplate findByUsername(String username);
}

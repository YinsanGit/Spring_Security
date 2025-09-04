package com.example.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDateTime;
import java.util.List;

public record UserResponse (
    String username,
    String password,
    String email,

    @JsonProperty("Full_Name") String fullName,

    @JsonProperty("Roles") List<String> roles,

    String status,

    @JsonProperty("attempt") int attempt,

    LocalDateTime created,

    LocalDateTime updated){

}







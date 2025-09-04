package com.example.exception;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class CustomMessageExeception extends RuntimeException{

    @JsonProperty("message")
    private String message;

    @JsonProperty("code")
    private String code;
}

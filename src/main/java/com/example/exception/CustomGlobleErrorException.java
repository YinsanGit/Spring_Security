package com.example.exception;

import com.example.dto.ResponseErrorTemplate;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

public class CustomGlobleErrorException extends ResponseEntityExceptionHandler {

    @ExceptionHandler(CustomMessageExeception.class)
    public ResponseEntity<ResponseErrorTemplate> handlerErrorException(CustomMessageExeception ex){
        return ResponseEntity.ok(
                new ResponseErrorTemplate(
                        ex.getMessage(),
                        ex.getCode(),
                        //null
                        new Object() // response to client with this sign {}
                )
        );
    }
}

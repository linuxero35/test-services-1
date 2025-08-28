package com.test.backend.controller.advice;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import com.test.backend.dto.response.ResponseDTO;

@ControllerAdvice
public class GlobalExceptions {
	
	@ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ResponseDTO> notValidException(MethodArgumentNotValidException ex) {
        return new ResponseEntity<>(ResponseDTO.builder().message(ex.getMessage()).build(), HttpStatus.BAD_REQUEST);
    }
	
	@ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ResponseDTO> notReadableException(MethodArgumentNotValidException ex) {
        return new ResponseEntity<>(ResponseDTO.builder().message(ex.getMessage()).build(), HttpStatus.BAD_REQUEST);
    }
}

package com.personal.devDictionary.exception;

import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ApiException.class)
    public ResponseEntity<ErrorResponse> api(ApiException ex) {
        return ResponseEntity
                .status(ex.getStatus())
                .body(new ErrorResponse(ex.getCode(), ex.getMessage()));
    }

    // @Valid 검증 실패 시 필드별 오류 메시지를 HTTP 400으로 반환
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> validation(MethodArgumentNotValidException ex) {
        Map<String, String> fields = new LinkedHashMap<>();

        for(FieldError e: ex.getBindingResult().getFieldErrors()) {
            fields.putIfAbsent(e.getField(), e.getDefaultMessage());
        }
        return  ResponseEntity
                .badRequest()
                .body(
                        new ErrorResponse(
                                "VALIDATION_ERROR", "입력값 확인하시오", fields
                        )
                );
    }

    // JSON 형식 오류, 데이터 타입 불일치 등을 400 으로 반환
    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    public ResponseEntity<ErrorResponse> bad(Exception ex) {
        return ResponseEntity
                .badRequest()
                .body(
                        new ErrorResponse(
                                "BAD_REQUEST", "요청 형식이 올바르지 않음"
                        )
                );
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> unknown(Exception ex) {
        return ResponseEntity
                .status(500)
                .body(
                        new ErrorResponse(
                                "SERVER_ERROR", "서버 오류가 발생했습니다"
                        )
                );

    }
}

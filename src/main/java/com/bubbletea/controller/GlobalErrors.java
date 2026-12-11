package com.bubbletea.controller;

import com.bubbletea.dto.ApiError;
import com.bubbletea.service.ShopRuleException;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalErrors {
    @ExceptionHandler(ShopRuleException.class)
    public ResponseEntity<ApiError> onShopRule(ShopRuleException ex) {
        ApiError payload = new ApiError(ex.getHttpStatus(), ex.getCode(), ex.getMessage());
        return ResponseEntity.status(ex.getHttpStatus()).body(payload);
    }

    @ExceptionHandler({MethodArgumentNotValidException.class, HttpMessageNotReadableException.class})
    public ResponseEntity<ApiError> onBadInput(Exception ex) {
        return ResponseEntity.badRequest()
            .body(new ApiError(400, "INVALID_DATA", "Missing or invalid request field"));
    }
}

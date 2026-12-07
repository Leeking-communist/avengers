package com.bubbletea.dto;

public record ApiError(int status, String error, String message) { }

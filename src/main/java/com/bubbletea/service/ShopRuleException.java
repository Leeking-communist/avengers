package com.bubbletea.service;

public class ShopRuleException extends RuntimeException {
    private final int httpStatus;
    private final String code;

    public ShopRuleException(int httpStatus, String code, String detail) {
        super(detail);
        this.httpStatus = httpStatus;
        this.code = code;
    }

    public static ShopRuleException notFound(String code, String detail) {
        return new ShopRuleException(404, code, detail);
    }

    public static ShopRuleException badRequest(String code, String detail) {
        return new ShopRuleException(400, code, detail);
    }

    public int getHttpStatus() { return httpStatus; }
    public String getCode() { return code; }
}

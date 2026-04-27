package com.fastpass.common.response;

import lombok.Getter;

@Getter
public class CommonResponse<T> {

    private final boolean success;
    private final String message;
    private final T data;

    private CommonResponse(boolean success, String message, T data) {
        this.success = success;
        this.message = message;
        this.data = data;
    }

    public static <T> CommonResponse<T> success(String message, T data) {
        return new CommonResponse<>(true, message, data);
    }

    public static CommonResponse<Void> success(String message) {
        return new CommonResponse<>(true, message, null);
    }

    public static CommonResponse<Void> fail(String message) {
        return new CommonResponse<>(false, message, null);
    }
}

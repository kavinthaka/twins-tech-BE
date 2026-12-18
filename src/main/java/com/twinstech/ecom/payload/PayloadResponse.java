package com.twinstech.ecom.payload;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.twinstech.ecom.enums.MessageStatus;
import org.springframework.http.HttpStatus;

public record PayloadResponse<T>(
        @JsonProperty("status_code") int statusCode,
        @JsonProperty("message_status") MessageStatus messageStatus,
        String message,
        T data
) {
    public static <T> PayloadResponse<T> success(String message, T data) {
        return new PayloadResponse<>(HttpStatus.OK.value(), MessageStatus.SUCCESS, message, data);
    }

    public static <T> PayloadResponse<T> created(String message, T data) {
        return new PayloadResponse<>(HttpStatus.CREATED.value(), MessageStatus.SUCCESS, message, data);
    }

    public static <T> PayloadResponse<T> error(HttpStatus status, String message) {
        return new PayloadResponse<>(status.value(), MessageStatus.ERROR, message, null);
    }

    public static <T> PayloadResponse<T> forbidden(String message) {
        return new PayloadResponse<>(HttpStatus.FORBIDDEN.value(), MessageStatus.FORBIDDEN, message, null);
    }

    public static <T> PayloadResponse<T> warning(String message, T data) {
        return new PayloadResponse<>(HttpStatus.OK.value(), MessageStatus.WARNING, message, data);
    }

    public static <T> PayloadResponse<T> info(String message, T data) {
        return new PayloadResponse<>(HttpStatus.OK.value(), MessageStatus.INFO, message, data);
    }
}

package com.example.Utils;

import java.time.LocalDateTime;

public class ApiResponse<T, M> {

    private int status;
    private String message;
    private T data;
    private M meta;         // Meta có kiểu rõ ràng
    private Object error;
    private LocalDateTime timestamp;

    // Constructors
    public ApiResponse() {
    }

    public ApiResponse(int status, String message, T data, M meta, Object error, LocalDateTime timestamp) {
        this.status = status;
        this.message = message;
        this.data = data;
        this.meta = meta;
        this.error = error;
        this.timestamp = timestamp;
    }

    // Getters & Setters
    public int getStatus() { return status; }
    public void setStatus(int status) { this.status = status; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public T getData() { return data; }
    public void setData(T data) { this.data = data; }

    public M getMeta() { return meta; }
    public void setMeta(M meta) { this.meta = meta; }

    public Object getError() { return error; }
    public void setError(Object error) { this.error = error; }

    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }

    // Helper static factory
    public static <T, M> ApiResponse<T, M> success(T data, int status, String message, M meta) {
        return new ApiResponse<>(status, message, data, meta, null, LocalDateTime.now());
    }

    public static <T, M> ApiResponse<T, M> error(String message, int status, Object error) {
        return new ApiResponse<>(status, message, null, null, error, LocalDateTime.now());
    }
}

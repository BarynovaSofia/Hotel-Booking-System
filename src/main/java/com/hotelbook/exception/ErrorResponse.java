package com.hotelbook.exception;

import java.time.LocalDateTime;

public class ErrorResponse {

    //Дата и время когда произошла ошибка
    private LocalDateTime timestamp;

    private int status;

    //Тип ошибки
    private String error;

    // Сообщение об ошибке
    private String message;

    //Путь (URL) где произошла ошибка
    private String path;

    /**
     * Конструктор без параметров
     */
    public ErrorResponse() {
        this.timestamp = LocalDateTime.now();
    }

    /**
     * Конструктор с основными параметрами
     * @param status - HTTP статус код
     * @param error - тип ошибки
     * @param message - сообщение об ошибке
     * @param path - путь где произошла ошибка
     */
    public ErrorResponse(int status, String error, String message, String path) {
        this.timestamp = LocalDateTime.now();
        this.status = status;
        this.error = error;
        this.message = message;
        this.path = path;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public int getStatus() {
        return status;
    }

    public String getError() {
        return error;
    }

    public String getMessage() {
        return message;
    }

    public String getPath() {
        return path;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public void setError(String error) {
        this.error = error;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public void setPath(String path) {
        this.path = path;
    }

    @Override
    public String toString() {
        return "ErrorResponse{" +
                "timestamp=" + timestamp +
                ", status=" + status +
                ", error='" + error + '\'' +
                ", message='" + message + '\'' +
                ", path='" + path + '\'' +
                '}';
    }
}

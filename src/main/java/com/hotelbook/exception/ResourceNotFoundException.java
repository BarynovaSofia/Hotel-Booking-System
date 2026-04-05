package com.hotelbook.exception;

//ResourceNotFoundException - исключение которое выбрасывается когда ресурс не найден
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }

    public ResourceNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}

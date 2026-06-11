package com.remotequeue.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class QueueException extends RuntimeException {

    private final HttpStatus status;

    public QueueException(String message, HttpStatus status) {
        super(message);
        this.status = status;
    }

    public QueueException(String message) {
        this(message, HttpStatus.BAD_REQUEST);
    }
}

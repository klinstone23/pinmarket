package com.pinmarket.exception;

public class StoryLimitExceededException extends RuntimeException {
    public StoryLimitExceededException(String message) {
        super(message);
    }
}

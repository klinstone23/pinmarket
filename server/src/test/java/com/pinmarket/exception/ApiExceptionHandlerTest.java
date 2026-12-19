package com.pinmarket.exception;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpInputMessage;
import static org.mockito.Mockito.mock;
import org.springframework.http.converter.HttpMessageNotReadableException;

class ApiExceptionHandlerTest {

    @Test
    void unreadableRequestBodyReturnsBadRequest() {
        ApiExceptionHandler handler = new ApiExceptionHandler();

        var response = handler.unreadable(
            new HttpMessageNotReadableException("Invalid JSON", mock(HttpInputMessage.class))
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isEqualTo(
            java.util.Map.of("error", "Invalid request body")
        );
    }
}

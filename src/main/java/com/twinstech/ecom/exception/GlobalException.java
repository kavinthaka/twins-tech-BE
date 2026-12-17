package com.twinstech.ecom.exception;

import com.twinstech.ecom.enums.MessageStatus;
import com.twinstech.ecom.payload.PayloadResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@RestControllerAdvice
public class GlobalException extends ResponseEntityExceptionHandler {
    private static final String SERVER_ERROR_MESSAGE = "An unexpected error occurred. Please try again later.";

    @ExceptionHandler(CommonException.class)
    public ResponseEntity<PayloadResponse<?>> handleCommonException(CommonException ex) {
        int code = ex.getCode();
        if (code >= 500) {
            logger.error("Request failed with HTTP " + code, ex);
            return ResponseEntity.status(code).body(new PayloadResponse<>(code, MessageStatus.ERROR,
                    SERVER_ERROR_MESSAGE, null));
        }

        PayloadResponse<?> response = new PayloadResponse<>(code, MessageStatus.ERROR, ex.getMessage(), ex.getData());
        return ResponseEntity.status(code).body(response);
    }

    @Override
    protected ResponseEntity<Object> handleExceptionInternal(Exception ex,
                                                             Object body,
                                                             HttpHeaders headers,
                                                             HttpStatusCode status,
                                                             WebRequest request) {
        HttpStatus knownStatus = HttpStatus.resolve(status.value());
        String message = knownStatus == null ? "Request failed" : knownStatus.getReasonPhrase();
        if (status.is5xxServerError()) {
            logger.error("Request failed with HTTP " + status.value(), ex);
            message = SERVER_ERROR_MESSAGE;
        } else if (ex instanceof MethodArgumentNotValidException validation) {
            message = validation.getBindingResult().getAllErrors().stream()
                    .map(error -> error.getDefaultMessage())
                    .filter(value -> value != null && !value.isBlank())
                    .findFirst()
                    .orElse("Validation failed");
        }

        PayloadResponse<?> response = status.value() == 403
                ? PayloadResponse.forbidden("You do not have permission to access this resource")
                : new PayloadResponse<>(status.value(), MessageStatus.ERROR, message, null);
        return super.handleExceptionInternal(ex, response, headers, status, request);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Object> handleAccessDenied(AccessDeniedException ex, WebRequest request) {
        return handleExceptionInternal(ex, null, HttpHeaders.EMPTY, HttpStatus.FORBIDDEN, request);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Object> handleUnexpected(Exception ex, WebRequest request) {
        return handleExceptionInternal(ex, null, HttpHeaders.EMPTY, HttpStatus.INTERNAL_SERVER_ERROR, request);
    }
}

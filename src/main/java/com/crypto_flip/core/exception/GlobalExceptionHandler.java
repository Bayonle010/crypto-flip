package com.crypto_flip.core.exception;

import com.crypto_flip.core.GenericResponse.ApiResponse;
import com.crypto_flip.core.GenericResponse.ResponseUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;


@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ResponseEntity<ApiResponse> handleValidationsException(MethodArgumentNotValidException ex){
        log.error("An Unexpected error occurred in Method Argument : {}", ex.getMessage());

        String fieldName = ex.getBindingResult().getFieldError() != null ?
                ex.getBindingResult().getFieldError().getField() : "";

        String errorMessage = ex.getBindingResult().getFieldError() != null ?
               ex.getBindingResult().getFieldError().getDefaultMessage() : "Validation error";


        ApiResponse errorResponse = ResponseUtil.error(
                HttpStatus.BAD_REQUEST.value(), "error with " +  fieldName, errorMessage, null
        );

        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }


    @ExceptionHandler(MissingServletRequestPartException.class)
    public ResponseEntity<ApiResponse> handleMissingPart(MissingServletRequestPartException ex) {
        log.error("An Unexpected error occurred: {}", ex.getMessage());

        ApiResponse  errorResponse = ResponseUtil.error(
                HttpStatus.BAD_REQUEST.value(),
                "The required part '" + ex.getRequestPartName() + "' is not present",
                ex.getMessage(), null);
        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }

    // Handle unsupported media type (e.g., wrong Content-Type)
    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    @ResponseStatus(HttpStatus.UNSUPPORTED_MEDIA_TYPE)
    public ResponseEntity<ApiResponse> handleHttpMediaTypeNotSupportedException(HttpMediaTypeNotSupportedException ex) {

        log.error("Unsupported Content-Type: {}", ex.getContentType());

        ApiResponse errorResponse = ResponseUtil.error(
                HttpStatus.UNSUPPORTED_MEDIA_TYPE.value(),
                "Unsupported Content-Type. Expected 'multipart/form-data', but received: " + ex.getContentType(),
                ex.getMessage(),
                 null
        );

        return new ResponseEntity<>(errorResponse, HttpStatus.UNSUPPORTED_MEDIA_TYPE);
    }


    //Handle Custom exceptions (e.g UserAlreadyExistsException)
    @ExceptionHandler(UserAlreadyExistsException.class)
    public ResponseEntity<ApiResponse> handleUserAlreadyExistsException(UserAlreadyExistsException e){

        log.error("Incoming duplicate user {}", e.getMessage());

        ApiResponse errorResponse = ResponseUtil.error(
                HttpStatus.CONFLICT.value(),"user already exist", e.getMessage(), null);
        return new ResponseEntity<>(errorResponse, HttpStatus.CONFLICT);
    }

    @ExceptionHandler(InvalidCredentialException.class)
    public ResponseEntity<ApiResponse> handleInvalidCredentialsException(InvalidCredentialException e) {
        log.error("An unexpected error occurred {}", e.getMessage());

        ApiResponse errorResponse = ResponseUtil.error(
                HttpStatus.UNAUTHORIZED.value(), "Invalid Credential", e.getMessage(), null);

        return new ResponseEntity<>(errorResponse, HttpStatus.UNAUTHORIZED);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse> handleUncaughtException(Exception e){
        log.error("An Unexpected error {} " , e.getMessage(), e);

        ApiResponse errorResponse = ResponseUtil.error(
                HttpStatus.INTERNAL_SERVER_ERROR.value(),"Something went wrong ", e.getMessage(), null);
        return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);

    }

    @ExceptionHandler(NetworkConnectivityException.class)
    public ResponseEntity<ApiResponse> handleNetworkConnectivityException(NetworkConnectivityException e) {
        log.error("Network connectivity issue: {}", e.getMessage());

        ApiResponse errorResponse = ResponseUtil.error(
                HttpStatus.SERVICE_UNAVAILABLE.value(), "InternetConnection Error.", e.getMessage(), null
        );

        return new ResponseEntity<>(errorResponse, HttpStatus.SERVICE_UNAVAILABLE);
    }

    @ExceptionHandler(InvalidFileException.class)
    public ResponseEntity<ApiResponse> handleInvalidFileException(InvalidFileException e) {
        log.error("Unsupported Media file {}", e.getMessage());

        ApiResponse errorResponse = ResponseUtil.error(
                HttpStatus.UNSUPPORTED_MEDIA_TYPE.value(), e.getMessage(), "unsupported file format",null);

        return new ResponseEntity<>(errorResponse, HttpStatus.UNSUPPORTED_MEDIA_TYPE);
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiResponse> handleResourceNotFound(ResourceNotFoundException ex) {
        log.error("Resource not found {}", ex.getMessage());

        ApiResponse errorResponse = ResponseUtil.error(
                HttpStatus.NOT_FOUND.value(), "resource not found", ex.getMessage(),null);

        return new ResponseEntity<>(errorResponse, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<ApiResponse> handleBadRequestException(BadRequestException e){
        log.error("Bad request {} ", e.getMessage());
        ApiResponse errorResponse = ResponseUtil.error(
                HttpStatus.BAD_REQUEST.value(),"Bad Request",  e.getMessage() , null);
        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiResponse> handleIllegalArgumentException(IllegalArgumentException e){
        log.error("Enum Conversion error {} ", e.getMessage());
        ApiResponse errorResponse = ResponseUtil.error(
                HttpStatus.BAD_REQUEST.value(),"Illegal Argument", e.getMessage(), null
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
    }

    @ExceptionHandler(CredentialsExpiredException.class)
    public ResponseEntity<ApiResponse> handleCredentialsExpiredException(CredentialsExpiredException e){
        log.error("Jwt Expiration Error {} ", e.getMessage());
        ApiResponse errorResponse = ResponseUtil.error(
                HttpStatus.UNAUTHORIZED.value(),"Jwt credential error", e.getMessage(), null
        );
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorResponse);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiResponse> handleAccessDeniedException(AccessDeniedException e){
        log.error("AccessDenied  {} ", e.getMessage());
        ApiResponse errorResponse = ResponseUtil.error(
                HttpStatus.FORBIDDEN.value(), "Access Denied", e.getMessage(), null
        );
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(errorResponse);
    }


    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ResponseEntity<ApiResponse> handleTypeMismatch(MethodArgumentTypeMismatchException ex){
        String param = ex.getName();
        Object value = ex.getValue();
        String expected = expectedFormat(param);
        return ResponseEntity.badRequest().body(
                ResponseUtil.error(400,
                        "Expected " + expected + ".",
                        "Invalid value for '" + param + "': '" + value + "'.",
                        null)
        );
    }

    @ExceptionHandler(BindException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ResponseEntity<ApiResponse> handleBind(BindException ex) {
        var fe = ex.getFieldErrors().isEmpty() ? null : ex.getFieldErrors().getFirst();
        String param = fe != null ? fe.getField() : "parameter";
        String value = fe != null && fe.getRejectedValue() != null ? fe.getRejectedValue().toString() : "";
        String expected = expectedFormat(param);
        return ResponseEntity.badRequest().body(
                ResponseUtil.error(400,
                        "Invalid value for '" + param + "': '" + value + "'.",
                        "Expected " + expected + ".",
                        null)
        );
    }

    private String expectedFormat(String param) {
        return switch (param) {
            case "start", "end" -> "ISO-8601 instant (UTC), e.g. 2025-10-06T00:00:00Z";
            case "startDate", "endDate" -> "date (YYYY-MM-DD), e.g. 2025-10-06";
            default -> "a valid value";
        };
    }




}

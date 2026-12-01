package com.employee.exception;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorReponse> handleResourceNotFoundException(ResourceNotFoundException ex){
        ErrorReponse error= new ErrorReponse(ex.getMessage(), ex.getStatus());
        return new ResponseEntity<>(error,ex.getStatus());
    }

    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<ErrorReponse> handleBadRequestFoundException(BadRequestException ex) {
        ErrorReponse error = new ErrorReponse(ex.getMessage(), ex.getStatus());
        return new ResponseEntity<>(error, ex.getStatus());
    }

    @ExceptionHandler(MissingParameterException.class)
    public ResponseEntity<ErrorReponse> handleBadRequestFoundException(MissingParameterException ex) {
        ErrorReponse error = new ErrorReponse(ex.getMessage(), ex.getStatus());
        return new ResponseEntity<>(error, ex.getStatus());
    }

    @ExceptionHandler(CustomException.class)
    public ResponseEntity<ErrorReponse> handleCustomException(CustomException ex){
        ErrorReponse errorResponse=new ErrorReponse(ex.getMessage(),ex.getStatus());
        return ResponseEntity.status(ex.getStatus()).body(errorResponse);
    }
}

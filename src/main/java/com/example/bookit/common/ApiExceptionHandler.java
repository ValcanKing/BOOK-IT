package com.example.bookit.common;


import org.springframework.http.HttpStatus;

import java.net.http.HttpHeaders;
import java.util.Map;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.handler.annotation.support.MethodArgumentNotValidException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@RestControllerAdvice
public class ApiExceptionHandler extends ResponseEntityExceptionHandler{
    private static final Logger logger =LoggerFactory.getLogger(ApiExceptionHandler.class);

    @ExceptionHandler(NotFoundException.class)
    ProblemDetail handleNotFound(NotFoundException e){
        logger.warn("Resource not found {}",e.getMessage());
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND,e.getMessage());
    }
    @ExceptionHandler(ConflictException.class)
    ProblemDetail handleConflictException(ConflictException e){
        logger.warn("Conflict Occurred {}",e.getMessage());
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT,e.getMessage());
    }
    @ExceptionHandler(BusinessRuleException.class)
    ProblemDetail handleBusinessRuleException(BusinessRuleException e){
        logger.warn("Business Rule Violation: {}",e.getMessage());
        return ProblemDetail.forStatusAndDetail(HttpStatus.UNPROCESSABLE_CONTENT,e.getMessage());
    }
    @ExceptionHandler(BadCredentialsException.class)
    ProblemDetail handleBadCredentialException(BadCredentialsException ex){
        logger.warn("Authentication failed for given Credentials: {}",ex.getMessage());
        return ProblemDetail.forStatusAndDetail(HttpStatus.UNAUTHORIZED,"Invalid email or password");
    }
    @ExceptionHandler(AccessDeniedException.class)
    ProblemDetail handleAccessDenied(AccessDeniedException ex){
        logger.warn("Access Denied: {}",ex.getMessage());
        return ProblemDetail.forStatusAndDetail(HttpStatus.FORBIDDEN,"You are not allowed to do that.");
    }
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException e, HttpHeaders header,HttpStatus status,WebRequest request){
        Map<String,String> errors =e.getBindingResult().getFieldErrors().stream()
            .collect(Collectors.toMap(FieldError::getField, fe->fe.getDefaultMessage() == null ? "invalid" : fe.getDefaultMessage(),(first,second) -> first));
        logger.warn("Request Validation Failed. Errors: {}",errors);
        ProblemDetail problems=ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,"Validation Failed");
        problems.setProperty("errors",errors);
        return ResponseEntity.badRequest().body(problems);
    }
}

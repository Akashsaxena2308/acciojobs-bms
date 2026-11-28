package com.acciojobs.bookmyshow.exception;

import com.acciojobs.bookmyshow.controller.MovieApi;
import org.apache.catalina.connector.Response;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice(basePackageClasses = MovieApi.class)
public class BmsErrors {
    public record ErrorBody(String message){

    }

    @ExceptionHandler(BmsMissing.class)
    ResponseEntity<ErrorBody> missing(BmsMissing exception){
        return ResponseEntity.status(404).body(new ErrorBody(exception.getMessage()));
    }

    @ExceptionHandler(BmsConflict.class)
    ResponseEntity<ErrorBody> conflict(BmsConflict exception){
        return ResponseEntity.status(409).body(new ErrorBody(exception.getMessage()));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    ResponseEntity<ErrorBody> integrity(DataIntegrityViolationException exception){
        return ResponseEntity.status(409).body(new ErrorBody(exception.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<ErrorBody> invalid(MethodArgumentNotValidException exception){
        return ResponseEntity.status(400).body(new ErrorBody(exception.getMessage()));
    }
}

package com.example.booking_service.exception;

import com.example.booking_service.exception.ErrorResponse;
import com.example.booking_service.exception.BookingException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.ArrayList;
import java.util.List;


@RestControllerAdvice
@Slf4j
public class BookingExceptionHandler {
    //translates the exception into a response (ErrorResponse)
    @ExceptionHandler(BookingException.class)
    ResponseEntity<?> handleException(BookingException exception) {
        ErrorCodeEnum errorDetail = exception.getErrorCode();

        return ResponseEntity
                .status(errorDetail.getStatus())
                .body(new ErrorResponse(errorDetail.name(), errorDetail.getMessage()));
    }

    //handler buat @Validation kalo ke langgar
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<?> handleValidation(MethodArgumentNotValidException exception){
        List<String> errorList = new ArrayList<>();
        //getBindingResult -> hasil semua validation yang error
        //getFieldErrors -> semua nama field yang validationnya ga pass
        for(FieldError error : exception.getBindingResult().getFieldErrors()){
            errorList.add(error.getField() + ": " + error.getDefaultMessage());
        }

        String message = String.join("; ", errorList);
        return ResponseEntity
                .badRequest()
                .body(new ErrorResponse("VALIDATION_FAILED", message));
    }

}

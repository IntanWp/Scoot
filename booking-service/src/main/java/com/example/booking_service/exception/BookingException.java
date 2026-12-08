package com.example.booking_service.exception;

import lombok.Getter;

@Getter
public class BookingException extends RuntimeException{
    private ErrorCodeEnum errorCode;

    public BookingException(ErrorCodeEnum errorCode) {
        //cuman carry ErrorCode up ke Handler
        //di Service throw new yang ini
        super(errorCode.getMessage());
        this.errorCode = errorCode;
    }
}

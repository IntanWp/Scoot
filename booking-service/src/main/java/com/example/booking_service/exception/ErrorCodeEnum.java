package com.example.booking_service.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public enum ErrorCodeEnum {
    //catalog of every error in the booking_service and what each HTTP status mean
    ROOM_NOT_FOUND(HttpStatus.NOT_FOUND, "Room not found"),
    BOOKING_NOT_FOUND(HttpStatus.NOT_FOUND, "Booking not found"),
    USER_NOT_FOUND(HttpStatus.NOT_FOUND, "User not found"),
    INCIDENT_NOT_FOUND(HttpStatus.NOT_FOUND, "Incident not found"),
    SETTING_NOT_FOUND(HttpStatus.NOT_FOUND, "Incident not found"),
    ROOM_ALREADY_EXISTS(HttpStatus.NOT_FOUND, "Room already exists, please choose a different name"),
    ROOMID_IS_AN_INTEGER(HttpStatus.BAD_REQUEST, "RoomId has to be an integer, please try again"),
    NO_AVAILABLE_ROOMS(HttpStatus.NOT_FOUND, "There are no available rooms")
    ;

    private HttpStatus status;
    private String message;

    ErrorCodeEnum(HttpStatus status, String message){
        this.status = status;
        this.message = message;
    }
}

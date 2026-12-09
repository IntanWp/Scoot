package com.example.booking_service.model.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateRoomRequest {
    @NotBlank
    private String name;

    @Min(1)
    @NotNull
    private Integer capacity;

    private Boolean isActive = true;
}

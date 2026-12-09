package com.example.booking_service.controller;


import com.example.booking_service.model.Room;
import com.example.booking_service.model.dto.request.CreateRoomRequest;
import com.example.booking_service.model.dto.request.UpdateRoomRequest;
import com.example.booking_service.service.RoomService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/rooms")
public class RoomController {
    private final RoomService roomService;

    public RoomController(RoomService roomService) {

        this.roomService = roomService;
    }

    @GetMapping
    public List<Room> getAllUsers(){

        return roomService.getAllRooms();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Room  createRoom(@Valid @RequestBody CreateRoomRequest request){

        return roomService.createRoom(request);
    }

    @GetMapping("/{roomId}")
    public Room getUserById(@PathVariable String roomId){

        return roomService.findById(roomId);
    }

    @PatchMapping("/{roomId}")
    public Room updateRoom(@PathVariable String roomId, @Valid @RequestBody UpdateRoomRequest request){
        return roomService.updateRoom(roomId, request);
    }
}

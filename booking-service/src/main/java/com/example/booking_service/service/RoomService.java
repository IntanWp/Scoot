package com.example.booking_service.service;

import com.example.booking_service.exception.BookingException;
import com.example.booking_service.exception.ErrorCodeEnum;
import com.example.booking_service.mapper.RoomMapper;
import com.example.booking_service.model.Room;
import com.example.booking_service.model.dto.request.CreateRoomRequest;
import com.example.booking_service.model.dto.request.UpdateRoomRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
public class RoomService {
    @Autowired
    RoomMapper roomMapper;

    public List<Room> getAllRooms(){

        return roomMapper.selectList(null); //no WHERE condition, so selects all
    }

    public Room createRoom(CreateRoomRequest request){
        Room newRoom;
        
        if(request.getIsActive() != null){
            newRoom = Room.builder()
                    .name(request.getName())
                    .capacity(request.getCapacity())
                    .isActive(request.getIsActive())
                    .build();
        }else{
            newRoom = Room.builder()
                    .name(request.getName())
                    .capacity(request.getCapacity())
                    .build();
        }


        try {
            roomMapper.insert(newRoom);
        } catch (DuplicateKeyException e) {
            throw new BookingException(ErrorCodeEnum.ROOM_ALREADY_EXISTS);
        }
        return roomMapper.selectById(newRoom.getRoomId());

    }

    public Room findById(String id){

        Room room = roomMapper.selectById(id);
        if (room == null) {
            throw new BookingException(ErrorCodeEnum.ROOM_NOT_FOUND);
        };
        return room;

    }

    public Room updateRoom(String id, UpdateRoomRequest request){

        Room room = roomMapper.selectById(id);
        if (room == null) {
            throw new BookingException(ErrorCodeEnum.ROOM_NOT_FOUND);
        };

        if(request.getName() != null){
            room.setName(request.getName());
        }

        if(request.getCapacity() != null){
            room.setCapacity(request.getCapacity());
        }

        if(request.getIsActive() != null){
            room.setActive(request.getIsActive());
        }

        roomMapper.updateById(room);

        return roomMapper.selectById(id);
    }

}

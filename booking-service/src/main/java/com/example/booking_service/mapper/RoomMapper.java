package com.example.booking_service.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.booking_service.model.Room;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDate;
import java.util.List;

@Mapper
public interface RoomMapper extends BaseMapper<Room> {
    List<Room> getAvailableRooms(@Param("date")LocalDate date, @Param("slotId") Integer slotId, @Param("attendeeCount") Integer attendeeCount);
}

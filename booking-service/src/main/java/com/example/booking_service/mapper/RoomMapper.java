package com.example.booking_service.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.booking_service.model.Room;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface RoomMapper extends BaseMapper<Room> {
}

package com.example.booking_service.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Data
@AllArgsConstructor
@Builder
@TableName("rooms")
public class Room {
    @TableId(type = IdType.AUTO)
    private Integer roomId;

    private String name;

    private Integer capacity;

    @TableField("is_active")
    private boolean isActive;
}

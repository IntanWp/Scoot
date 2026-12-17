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
@TableName("urgent_case_assignees")
public class IncidentCaseAssignee {

    @TableId(value = "case_id", type = IdType.INPUT)
    private String caseId;

    @TableField("user_id")
    private String userId;
}

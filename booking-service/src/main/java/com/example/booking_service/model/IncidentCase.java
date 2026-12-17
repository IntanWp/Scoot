package com.example.booking_service.model;


import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@TableName("urgent_case_cache")
public class IncidentCase {
    @TableId(value = "case_id", type = IdType.INPUT)
    private String caseId;

    private Integer priority;

    private String status;

    @TableField("first_received_at")
    private OffsetDateTime firstReceivedAt;

    @TableField("updated_at")
    private OffsetDateTime updatedAt;

//    private List<IncidentCaseAssignee> incidentCaseAssigneeList;



}

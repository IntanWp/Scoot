package com.example.booking_service.model.dto.request;


import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.example.booking_service.model.IncidentCaseAssignee;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.time.OffsetDateTime;
import java.util.List;

@Data
@AllArgsConstructor
@Builder

public class IncidentCaseRequest {

    private String caseId;

    private Integer priority;

    private String status;

    private OffsetDateTime createdAt;

    private List<String> incidentCaseAssigneeList;



}

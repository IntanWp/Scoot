package com.example.booking_service.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.booking_service.model.IncidentCase;
import com.example.booking_service.model.IncidentCaseAssignee;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface IncidentCaseMapper extends BaseMapper<IncidentCase> {

    int insertOrUpdateIncident(IncidentCase incidentCase);


}

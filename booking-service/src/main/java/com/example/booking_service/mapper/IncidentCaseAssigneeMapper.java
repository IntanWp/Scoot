package com.example.booking_service.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.booking_service.model.IncidentCaseAssignee;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface IncidentCaseAssigneeMapper extends BaseMapper<IncidentCaseAssignee> {

    int deleteByCaseId(String caseId);

}

package com.example.booking_service.service;

import com.example.booking_service.mapper.IncidentCaseAssigneeMapper;
import com.example.booking_service.mapper.IncidentCaseMapper;
import com.example.booking_service.model.IncidentCase;
import com.example.booking_service.model.IncidentCaseAssignee;
import com.example.booking_service.model.dto.request.IncidentCaseRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class IncidentService {
    @Autowired
    IncidentCaseMapper incidentCaseMapper;

    @Autowired
    IncidentCaseAssigneeMapper incidentCaseAssigneeMapper;


    public void insertOrUpdateIncident(IncidentCaseRequest request){

        IncidentCase checkIncident = incidentCaseMapper.selectById(request.getCaseId());

        IncidentCase incident = new IncidentCase();
        incident.setCaseId(request.getCaseId());
        incident.setPriority(request.getPriority());
        incident.setStatus(request.getStatus());

        incidentCaseMapper.insertOrUpdateIncident(incident);
        if(checkIncident == null){
            //no incident recorded, insert into table

            for(String userId: request.getIncidentCaseAssigneeList()){
                IncidentCaseAssignee newAssignee = new IncidentCaseAssignee(request.getCaseId(), userId);
                incidentCaseAssigneeMapper.insert(newAssignee);
            }
        }else{
            //update
            incidentCaseAssigneeMapper.deleteByCaseId(request.getCaseId());
            for(String userId: request.getIncidentCaseAssigneeList()){
                IncidentCaseAssignee newAssignee = new IncidentCaseAssignee(request.getCaseId(), userId);
                incidentCaseAssigneeMapper.insert(newAssignee);
            }
        }
    }
}

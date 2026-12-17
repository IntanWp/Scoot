package com.example.booking_service.controller;

import com.example.booking_service.model.dto.request.IncidentCaseRequest;
import com.example.booking_service.service.IncidentService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/incident")
public class IncidentWebhookController {
    private final IncidentService incidentService;

    public IncidentWebhookController(IncidentService incidentService) {
        this.incidentService = incidentService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.OK)
    public void receiveCase(IncidentCaseRequest request){
        incidentService.insertOrUpdateIncident(request);
    }
}

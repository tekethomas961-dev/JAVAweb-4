package com.example.demo.controller;

import com.example.demo.dto.OutboundRequest;
import com.example.demo.entity.OutboundRecord;
import com.example.demo.service.OutboundService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class OutboundController {

    private final OutboundService outboundService;

    public OutboundController(OutboundService outboundService) {
        this.outboundService = outboundService;
    }

    @PostMapping("/outbound")
    public OutboundRecord outbound(@RequestBody OutboundRequest request) {
        return outboundService.outboundProduct(request);
    }
}


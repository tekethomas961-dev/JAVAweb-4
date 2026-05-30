package com.example.demo.controller;

import com.example.demo.dto.OutboundStatistics;
import com.example.demo.service.OutboundReportService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ReportController {

    private final OutboundReportService outboundReportService;

    public ReportController(OutboundReportService outboundReportService) {
        this.outboundReportService = outboundReportService;
    }

    @GetMapping("/reports/outbound-statistics")
    public List<OutboundStatistics> outboundStatistics(
            @RequestParam(required = false) String categoryName,
            @RequestParam(required = false) String productName,
            @RequestParam(required = false) String startTime,
            @RequestParam(required = false) String endTime,
            @RequestParam(required = false) String operator) {
        return outboundReportService.searchStatistics(categoryName, productName, startTime, endTime, operator);
    }
}

package com.example.demo.service;

import com.example.demo.dto.OutboundStatistics;
import com.example.demo.mapper.OutboundReportMapper;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class OutboundReportService {

    private final OutboundReportMapper outboundReportMapper;

    public OutboundReportService(OutboundReportMapper outboundReportMapper) {
        this.outboundReportMapper = outboundReportMapper;
    }

    public List<OutboundStatistics> searchStatistics(
            String categoryName,
            String productName,
            String startTime,
            String endTime,
            String operator) {
        return outboundReportMapper.searchStatistics(categoryName, productName, startTime, endTime, operator);
    }
}


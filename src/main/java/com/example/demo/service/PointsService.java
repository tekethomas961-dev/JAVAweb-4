package com.example.demo.service;

import com.example.demo.dto.OrderEvent;
import com.example.demo.entity.PointsRecord;
import com.example.demo.mapper.PointsRecordMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PointsService {

    private static final Logger log = LoggerFactory.getLogger(PointsService.class);

    private final PointsRecordMapper pointsRecordMapper;

    public PointsService(PointsRecordMapper pointsRecordMapper) {
        this.pointsRecordMapper = pointsRecordMapper;
    }

    @Transactional
    public boolean grantPoints(OrderEvent event) {
        if (pointsRecordMapper.countByOrderNo(event.getOrderNo()) > 0) {
            log.info("points skipped because order was already handled, orderNo={}", event.getOrderNo());
            return false;
        }

        PointsRecord record = new PointsRecord();
        record.setOrderNo(event.getOrderNo());
        record.setUserId(event.getUserId());
        record.setPoints(event.getQuantity() * 10);
        try {
            pointsRecordMapper.insert(record);
            return true;
        } catch (DuplicateKeyException duplicate) {
            log.info("points duplicate insert ignored, orderNo={}", event.getOrderNo());
            return false;
        }
    }
}

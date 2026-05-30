package com.example.demo.service;

import com.example.demo.dto.OrderEvent;
import com.example.demo.entity.OrderStatus;
import com.example.demo.mapper.OrderMapper;
import com.example.demo.mapper.ProcessedStockOrderMapper;
import com.example.demo.mapper.StockMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StockService {

    private static final Logger log = LoggerFactory.getLogger(StockService.class);

    private final StockMapper stockMapper;
    private final OrderMapper orderMapper;
    private final ProcessedStockOrderMapper processedStockOrderMapper;

    public StockService(
            StockMapper stockMapper,
            OrderMapper orderMapper,
            ProcessedStockOrderMapper processedStockOrderMapper) {
        this.stockMapper = stockMapper;
        this.orderMapper = orderMapper;
        this.processedStockOrderMapper = processedStockOrderMapper;
    }

    @Transactional
    public StockProcessResult deduct(OrderEvent event) {
        try {
            processedStockOrderMapper.insert(event.getOrderNo());
        } catch (DuplicateKeyException duplicate) {
            log.info("stock duplicate event ignored, orderNo={}", event.getOrderNo());
            return StockProcessResult.DUPLICATE;
        }

        int affected = stockMapper.deductIfEnough(event.getProductId(), event.getQuantity());
        if (affected == 0) {
            orderMapper.updateStatus(event.getOrderNo(), OrderStatus.STOCK_FAILED);
            log.warn("stock insufficient, orderNo={}, productId={}, quantity={}",
                    event.getOrderNo(), event.getProductId(), event.getQuantity());
            return StockProcessResult.INSUFFICIENT;
        }

        orderMapper.updateStatus(event.getOrderNo(), OrderStatus.STOCK_DEDUCTED);
        log.info("stock deducted, orderNo={}, productId={}, quantity={}",
                event.getOrderNo(), event.getProductId(), event.getQuantity());
        return StockProcessResult.DEDUCTED;
    }
}

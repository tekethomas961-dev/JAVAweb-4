package com.example.demo.service;

import com.example.demo.dto.OutboundRequest;
import com.example.demo.entity.OutboundRecord;
import com.example.demo.entity.Product;
import com.example.demo.mapper.OutboundRecordMapper;
import com.example.demo.mapper.ProductMapper;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;

@Service
public class OutboundService {

    private final ProductMapper productMapper;
    private final OutboundRecordMapper outboundRecordMapper;

    public OutboundService(ProductMapper productMapper, OutboundRecordMapper outboundRecordMapper) {
        this.productMapper = productMapper;
        this.outboundRecordMapper = outboundRecordMapper;
    }

    @Transactional
    public OutboundRecord outboundProduct(OutboundRequest request) {
        validate(request);

        Product product = productMapper.findById(request.getProductId());
        if (product == null) {
            throw new IllegalArgumentException("Product does not exist: " + request.getProductId());
        }
        if (product.getStock() < request.getQuantity()) {
            throw new IllegalArgumentException("Insufficient stock for product: " + request.getProductId());
        }

        int updated = productMapper.updateStock(request.getProductId(), request.getQuantity());
        if (updated != 1) {
            throw new IllegalStateException("Failed to update stock for product: " + request.getProductId());
        }

        OutboundRecord record = new OutboundRecord();
        record.setProductId(request.getProductId());
        record.setQuantity(request.getQuantity());
        record.setOperator(request.getOperator());
        record.setOutTime(LocalDateTime.now());
        outboundRecordMapper.insert(record);
        return record;
    }

    private void validate(OutboundRequest request) {
        Assert.notNull(request, "request must not be null");
        Assert.notNull(request.getProductId(), "productId must not be null");
        Assert.notNull(request.getQuantity(), "quantity must not be null");
        Assert.isTrue(request.getQuantity() > 0, "quantity must be greater than 0");
    }
}


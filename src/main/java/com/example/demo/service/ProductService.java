package com.example.demo.service;

import com.example.demo.entity.Product;
import com.example.demo.mapper.ProductMapper;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class ProductService {

    private final ProductMapper productMapper;

    public ProductService(ProductMapper productMapper) {
        this.productMapper = productMapper;
    }

    public Product getProductDetailWithRecords(Integer id) {
        Product product = productMapper.findProductWithOutboundRecords(id);
        if (product == null) {
            throw new IllegalArgumentException("Product does not exist: " + id);
        }
        return product;
    }

    public List<Product> searchProductsByCondition(
            String name,
            Integer minStock,
            Integer maxStock,
            Integer categoryId) {
        return productMapper.searchProducts(name, minStock, maxStock, categoryId);
    }
}


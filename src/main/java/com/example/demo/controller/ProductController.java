package com.example.demo.controller;

import com.example.demo.entity.Product;
import com.example.demo.service.ProductService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping("/products/{id}/detail")
    public Product detail(@PathVariable Integer id) {
        return productService.getProductDetailWithRecords(id);
    }

    @GetMapping("/products/search")
    public List<Product> search(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Integer minStock,
            @RequestParam(required = false) Integer maxStock,
            @RequestParam(required = false) Integer categoryId) {
        return productService.searchProductsByCondition(name, minStock, maxStock, categoryId);
    }
}


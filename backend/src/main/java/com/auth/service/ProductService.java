package com.auth.service;

import com.auth.entity.Product;
import com.auth.mapper.ProductMapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductService {

    @Autowired
    private ProductMapper productMapper;

    public Page<Product> getProducts(int page, int size) {
        Page<Product> pageParam = new Page<>(page, size);
        QueryWrapper<Product> wrapper = new QueryWrapper<>();
        wrapper.eq("is_available", 1);
        wrapper.orderByAsc("sort_order");
        return productMapper.selectPage(pageParam, wrapper);
    }

    public Product getProductById(Long id) {
        Product product = productMapper.selectById(id);
        if (product == null) {
            throw new RuntimeException("商品不存在");
        }
        return product;
    }

    public List<Product> getProductsByCategory(String category) {
        QueryWrapper<Product> wrapper = new QueryWrapper<>();
        wrapper.eq("category", category);
        wrapper.eq("is_available", 1);
        wrapper.orderByAsc("sort_order");
        return productMapper.selectList(wrapper);
    }

    public List<Product> searchProducts(String keyword) {
        QueryWrapper<Product> wrapper = new QueryWrapper<>();
        wrapper.like("name", keyword)
                .or()
                .like("tags", keyword)
                .or()
                .like("description", keyword);
        wrapper.eq("is_available", 1);
        wrapper.orderByAsc("sort_order");
        return productMapper.selectList(wrapper);
    }
}

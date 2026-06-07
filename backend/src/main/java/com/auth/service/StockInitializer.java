package com.auth.service;

import com.auth.entity.Product;
import com.auth.mapper.ProductMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class StockInitializer {

    private static final String INVENTORY_KEY_PREFIX = "inventory:product:";

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Autowired
    private ProductMapper productMapper;

    /**
     * Initialize Redis stock for all products. Called by AuthApplication after seeding products.
     */
    public void initializeStock() {
        List<Product> products = productMapper.selectList(null);
        for (Product product : products) {
            String key = INVENTORY_KEY_PREFIX + product.getId();
            Boolean exists = stringRedisTemplate.hasKey(key);
            if (Boolean.FALSE.equals(exists)) {
                stringRedisTemplate.opsForValue().set(key, "100");
            }
        }
        System.out.println("Redis库存初始化完成，共处理 " + products.size() + " 个商品");
    }
}

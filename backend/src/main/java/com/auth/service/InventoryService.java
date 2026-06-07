package com.auth.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;

import java.util.Collections;

@Service
public class InventoryService {

    private static final String INVENTORY_KEY_PREFIX = "inventory:product:";

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Autowired
    private DefaultRedisScript<Long> deductStockScript;

    public boolean deductStock(Long productId, int quantity) {
        String key = INVENTORY_KEY_PREFIX + productId;
        Long result = stringRedisTemplate.execute(
                deductStockScript,
                Collections.singletonList(key),
                String.valueOf(quantity)
        );
        return result != null && result == 1;
    }

    public void restoreStock(Long productId, int quantity) {
        String key = INVENTORY_KEY_PREFIX + productId;
        stringRedisTemplate.opsForValue().increment(key, quantity);
    }

    public int getStock(Long productId) {
        String key = INVENTORY_KEY_PREFIX + productId;
        Object value = stringRedisTemplate.opsForValue().get(key);
        if (value == null) {
            return 0;
        }
        if (value instanceof Number) {
            return ((Number) value).intValue();
        }
        try {
            return Integer.parseInt(value.toString());
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}

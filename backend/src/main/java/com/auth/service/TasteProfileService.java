package com.auth.service;

import com.auth.entity.Order;
import com.auth.entity.OrderItem;
import com.auth.entity.Product;
import com.auth.entity.User;
import com.auth.mapper.OrderItemMapper;
import com.auth.mapper.OrderMapper;
import com.auth.mapper.ProductMapper;
import com.auth.mapper.UserMapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class TasteProfileService {

    @Autowired private OrderMapper orderMapper;
    @Autowired private OrderItemMapper orderItemMapper;
    @Autowired private ProductMapper productMapper;
    @Autowired private UserMapper userMapper;

    public Map<String, Object> getTasteProfile(Long userId) {
        Map<String, Object> profile = new LinkedHashMap<>();
        User user = userMapper.selectById(userId);
        if (user == null) {
            profile.put("error", "用户不存在");
            return profile;
        }

        List<Order> orders = orderMapper.selectByUserId(userId);
        if (orders == null) orders = Collections.emptyList();

        // Category counters
        Map<String, Integer> catCount = new HashMap<>();
        int totalItems = 0;

        for (Order order : orders) {
            List<OrderItem> items = orderItemMapper.selectByOrderId(order.getId());
            if (items == null) continue;
            for (OrderItem item : items) {
                totalItems += item.getQuantity();
                Product product = productMapper.selectById(item.getProductId());
                if (product != null && product.getCategory() != null) {
                    catCount.merge(product.getCategory(), item.getQuantity(), Integer::sum);
                }
            }
        }

        // Build radar scores (0-100)
        double fruitScore = 0, sweetScore = 0, healthyScore = 0, milkScore = 0;
        double coffeeScore = 0, exploreScore = 0, hotScore = 0, specialScore = 0;

        if (totalItems > 0) {
            fruitScore = normalize(catCount.getOrDefault("fruit", 0), totalItems);
            milkScore = normalize(catCount.getOrDefault("classic", 0) + catCount.getOrDefault("premium", 0), totalItems);
            coffeeScore = normalize(catCount.getOrDefault("coffee", 0), totalItems);
            hotScore = normalize(catCount.getOrDefault("hot", 0), totalItems);
            specialScore = normalize(catCount.getOrDefault("special", 0), totalItems);

            // Sweet bias: products in classic/premium tend to be sweeter
            int sweetCount = catCount.getOrDefault("classic", 0) + catCount.getOrDefault("premium", 0);
            sweetScore = normalize(sweetCount, totalItems);

            // Healthy: fruit + tea categories
            int healthyCount = catCount.getOrDefault("fruit", 0) + catCount.getOrDefault("tea", 0);
            healthyScore = normalize(healthyCount, totalItems);

            // Explore: number of unique products ordered / total unique products
            long uniqueProducts = countUniqueProducts(orders);
            long totalProducts = productMapper.selectCount(null);
            if (totalProducts > 0) {
                exploreScore = Math.min(100, (int)(uniqueProducts * 100.0 / Math.min(totalProducts, 20)));
            }
        }

        // Determine user tags
        List<String> tags = new ArrayList<>();
        if (sweetScore >= 60) tags.add("重度嗜甜");
        else if (sweetScore >= 30) tags.add("甜食爱好者");
        if (fruitScore >= 40) tags.add("果茶控");
        if (milkScore >= 50) tags.add("奶茶星人");
        if (coffeeScore >= 30) tags.add("咖啡因战士");
        if (healthyScore >= 50) tags.add("清爽养生派");
        if (exploreScore >= 50) tags.add("猎奇尝鲜王");
        if (hotScore >= 20) tags.add("暖饮爱好者");
        if (tags.isEmpty()) tags.add("新手上路");

        // Dominant tag determines theme
        String theme = "default";
        if (sweetScore > 50) theme = "caramel";
        else if (healthyScore > 40) theme = "matcha";
        else if (coffeeScore > 30) theme = "mocha";
        else if (fruitScore > 40) theme = "berry";
        else if (exploreScore > 50) theme = "sunset";

        profile.put("userId", userId);
        profile.put("username", user.getUsername());
        profile.put("totalOrders", orders.size());
        profile.put("totalItems", totalItems);
        profile.put("tags", tags);
        profile.put("theme", theme);

        // Radar data
        Map<String, Object> radar = new LinkedHashMap<>();
        radar.put("果茶控", (int) fruitScore);
        radar.put("嗜甜度", (int) sweetScore);
        radar.put("清爽养生", (int) healthyScore);
        radar.put("奶茶星人", (int) milkScore);
        radar.put("咖啡因需求", (int) coffeeScore);
        radar.put("尝鲜指数", (int) exploreScore);
        radar.put("暖饮偏好", (int) hotScore);
        radar.put("特调猎奇", (int) specialScore);
        profile.put("radar", radar);

        // Category breakdown
        Map<String, Integer> categories = new LinkedHashMap<>();
        categories.put("经典系列", catCount.getOrDefault("classic", 0));
        categories.put("果茶系列", catCount.getOrDefault("fruit", 0));
        categories.put("茶饮系列", catCount.getOrDefault("tea", 0));
        categories.put("特色系列", catCount.getOrDefault("premium", 0));
        categories.put("咖啡系列", catCount.getOrDefault("coffee", 0));
        categories.put("热饮系列", catCount.getOrDefault("hot", 0));
        categories.put("特调系列", catCount.getOrDefault("special", 0));
        profile.put("categories", categories);

        return profile;
    }

    private long countUniqueProducts(List<Order> orders) {
        Set<Long> productIds = new HashSet<>();
        for (Order order : orders) {
            List<OrderItem> items = orderItemMapper.selectByOrderId(order.getId());
            if (items != null) {
                for (OrderItem item : items) {
                    productIds.add(item.getProductId());
                }
            }
        }
        return productIds.size();
    }

    private double normalize(int categoryCount, int total) {
        if (total == 0) return 0;
        return Math.min(100, Math.round(categoryCount * 100.0 / total));
    }
}

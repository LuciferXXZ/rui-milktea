package com.auth.service;

import com.auth.dto.AdminStatsDTO;
import com.auth.entity.User;
import com.auth.entity.Order;
import com.auth.entity.Product;
import com.auth.mapper.UserMapper;
import com.auth.mapper.OrderMapper;
import com.auth.mapper.OrderItemMapper;
import com.auth.mapper.ProductMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;

@Service
public class AdminService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private OrderItemMapper orderItemMapper;

    @Autowired
    private ProductMapper productMapper;

    public AdminStatsDTO getStats() {
        AdminStatsDTO stats = new AdminStatsDTO();
        stats.setTotalUsers(userMapper.selectCount(null));
        stats.setTotalOrders(orderMapper.selectCount(null));
        stats.setTotalProducts(productMapper.selectCount(null));

        // Calculate total revenue from orders
        List<Order> orders = orderMapper.selectList(null);
        BigDecimal totalRevenue = BigDecimal.ZERO;
        for (Order order : orders) {
            if (order.getTotalPrice() != null) {
                totalRevenue = totalRevenue.add(order.getTotalPrice());
            }
        }
        stats.setTotalRevenue(totalRevenue);

        return stats;
    }

    public List<Map<String, Object>> getSalesRanking() {
        // Get all order items and aggregate by product
        List<com.auth.entity.OrderItem> allItems = orderItemMapper.selectList(null);
        Map<Long, Map<String, Object>> productSales = new LinkedHashMap<>();

        for (com.auth.entity.OrderItem item : allItems) {
            productSales.compute(item.getProductId(), (productId, map) -> {
                if (map == null) {
                    map = new HashMap<>();
                    map.put("productId", productId);
                    map.put("productName", item.getProductName());
                    map.put("productEmoji", item.getProductEmoji());
                    map.put("totalQuantity", 0L);
                    map.put("totalSales", BigDecimal.ZERO);
                }
                Long currentQty = ((Number) map.get("totalQuantity")).longValue();
                BigDecimal currentSales = (BigDecimal) map.get("totalSales");
                map.put("totalQuantity", currentQty + item.getQuantity());
                map.put("totalSales", currentSales.add(
                        item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity()))
                ));
                return map;
            });
        }

        // Sort by total quantity descending
        List<Map<String, Object>> ranking = new ArrayList<>(productSales.values());
        ranking.sort((a, b) -> {
            Long qtyA = ((Number) a.get("totalQuantity")).longValue();
            Long qtyB = ((Number) b.get("totalQuantity")).longValue();
            return qtyB.compareTo(qtyA);
        });

        return ranking;
    }

    public List<User> getAllUsers() {
        List<User> users = userMapper.selectList(null);
        // Remove password from response
        for (User user : users) {
            user.setPassword(null);
        }
        return users;
    }
}

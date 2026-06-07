package com.auth.service;

import com.auth.dto.OrderDTO;
import com.auth.dto.OrderItemDTO;
import com.auth.entity.*;
import com.auth.mapper.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class OrderService {

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private OrderItemMapper orderItemMapper;

    @Autowired
    private CartMapper cartMapper;

    @Autowired
    private CartItemMapper cartItemMapper;

    @Autowired
    private ProductMapper productMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private InventoryService inventoryService;

    @Transactional
    public OrderDTO createOrderFromCart(Long userId, String customerNotes) {
        Cart cart = cartMapper.selectByUserId(userId);
        if (cart == null) {
            throw new RuntimeException("购物车为空，请先添加商品");
        }

        List<CartItem> cartItems = cartItemMapper.selectByCartId(cart.getId());
        if (cartItems.isEmpty()) {
            throw new RuntimeException("购物车为空，请先添加商品");
        }

        // Step 1: Try to deduct stock for all items
        List<Long> deductedProducts = new ArrayList<>();
        try {
            for (CartItem cartItem : cartItems) {
                boolean success = inventoryService.deductStock(cartItem.getProductId(), cartItem.getQuantity());
                if (!success) {
                    String productName = cartItem.getProductName();
                    // Rollback all previously deducted stock
                    for (Long productId : deductedProducts) {
                        for (CartItem ci : cartItems) {
                            if (ci.getProductId().equals(productId)) {
                                inventoryService.restoreStock(productId, ci.getQuantity());
                                break;
                            }
                        }
                    }
                    throw new RuntimeException("商品 [" + productName + "] 库存不足，订单创建失败");
                }
                deductedProducts.add(cartItem.getProductId());
            }
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            // Rollback all deducted stock on unexpected error
            for (Long productId : deductedProducts) {
                for (CartItem ci : cartItems) {
                    if (ci.getProductId().equals(productId)) {
                        inventoryService.restoreStock(productId, ci.getQuantity());
                        break;
                    }
                }
            }
            throw new RuntimeException("订单创建失败: " + e.getMessage());
        }

        // Step 2: Calculate total price
        BigDecimal totalPrice = BigDecimal.ZERO;
        for (CartItem cartItem : cartItems) {
            BigDecimal itemTotal = cartItem.getProductPrice().multiply(BigDecimal.valueOf(cartItem.getQuantity()));
            totalPrice = totalPrice.add(itemTotal);
        }

        // Step 3: Generate order number
        String orderNumber = generateOrderNumber();

        // Step 4: Save Order
        Order order = new Order();
        order.setOrderNumber(orderNumber);
        order.setUserId(userId);
        order.setTotalPrice(totalPrice);
        order.setStatus("pending");
        order.setCustomerNotes(customerNotes);
        order.setOrderDate(LocalDateTime.now());
        orderMapper.insert(order);

        // Step 5: Save OrderItems
        List<OrderItem> orderItems = new ArrayList<>();
        for (CartItem cartItem : cartItems) {
            OrderItem orderItem = new OrderItem();
            orderItem.setOrderId(order.getId());
            orderItem.setProductId(cartItem.getProductId());
            orderItem.setProductName(cartItem.getProductName());
            orderItem.setProductEmoji(cartItem.getProductEmoji());
            orderItem.setQuantity(cartItem.getQuantity());
            orderItem.setUnitPrice(cartItem.getProductPrice());
            orderItemMapper.insert(orderItem);
            orderItems.add(orderItem);
        }

        // Step 6: Clear cart
        cartItemMapper.deleteByCartId(cart.getId());

        // Step 7: Build and return DTO
        User user = userMapper.selectById(userId);
        return buildOrderDTO(order, orderItems, user);
    }

    public List<OrderDTO> getUserOrders(Long userId) {
        List<Order> orders = orderMapper.selectByUserId(userId);
        List<OrderDTO> dtos = new ArrayList<>();
        for (Order order : orders) {
            List<OrderItem> orderItems = orderItemMapper.selectByOrderId(order.getId());
            User user = userMapper.selectById(userId);
            dtos.add(buildOrderDTO(order, orderItems, user));
        }
        return dtos;
    }

    public OrderDTO getOrderById(Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        List<OrderItem> orderItems = orderItemMapper.selectByOrderId(orderId);
        User user = userMapper.selectById(order.getUserId());
        return buildOrderDTO(order, orderItems, user);
    }

    public List<OrderDTO> getAllOrders() {
        List<Order> orders = orderMapper.selectList(null);
        List<OrderDTO> dtos = new ArrayList<>();
        for (Order order : orders) {
            List<OrderItem> orderItems = orderItemMapper.selectByOrderId(order.getId());
            User user = userMapper.selectById(order.getUserId());
            dtos.add(buildOrderDTO(order, orderItems, user));
        }
        return dtos;
    }

    public List<OrderDTO> getOrdersByStatus(String status) {
        List<Order> orders = orderMapper.selectByStatus(status);
        List<OrderDTO> dtos = new ArrayList<>();
        for (Order order : orders) {
            List<OrderItem> orderItems = orderItemMapper.selectByOrderId(order.getId());
            User user = userMapper.selectById(order.getUserId());
            dtos.add(buildOrderDTO(order, orderItems, user));
        }
        return dtos;
    }

    private String generateOrderNumber() {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String uuid = UUID.randomUUID().toString().replace("-", "").substring(0, 6).toUpperCase();
        return "ORD" + timestamp + uuid;
    }

    private OrderDTO buildOrderDTO(Order order, List<OrderItem> orderItems, User user) {
        OrderDTO dto = new OrderDTO();
        dto.setId(order.getId());
        dto.setOrderNumber(order.getOrderNumber());
        dto.setUserId(order.getUserId());
        dto.setUsername(user != null ? user.getUsername() : null);
        dto.setTotalPrice(order.getTotalPrice());
        dto.setStatus(order.getStatus());
        dto.setCustomerNotes(order.getCustomerNotes());
        dto.setOrderDate(order.getOrderDate());
        dto.setCreatedAt(order.getCreatedAt());

        List<OrderItemDTO> itemDTOs = new ArrayList<>();
        for (OrderItem item : orderItems) {
            OrderItemDTO itemDTO = new OrderItemDTO();
            itemDTO.setId(item.getId());
            itemDTO.setProductId(item.getProductId());
            itemDTO.setProductName(item.getProductName());
            itemDTO.setProductEmoji(item.getProductEmoji());
            itemDTO.setQuantity(item.getQuantity());
            itemDTO.setUnitPrice(item.getUnitPrice());
            itemDTO.setItemTotalPrice(item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
            itemDTOs.add(itemDTO);
        }
        dto.setOrderItems(itemDTOs);

        return dto;
    }
}

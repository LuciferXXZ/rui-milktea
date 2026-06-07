package com.auth.controller;

import com.auth.dto.CartDTO;
import com.auth.service.CartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    @Autowired
    private CartService cartService;

    @GetMapping("/{userId}")
    public ResponseEntity<CartDTO> getCart(@PathVariable Long userId) {
        CartDTO cart = cartService.getCartByUserId(userId);
        return ResponseEntity.ok(cart);
    }

    @PostMapping("/{userId}/add")
    public ResponseEntity<Map<String, Object>> addToCart(
            @PathVariable Long userId,
            @RequestParam Long productId,
            @RequestParam(defaultValue = "1") Integer quantity,
            @RequestParam(required = false) String sugarLevel,
            @RequestParam(required = false) String cupSize,
            @RequestParam(required = false) String toppings,
            @RequestParam(required = false) String iceLevel) {
        try {
            cartService.addToCart(userId, productId, quantity, sugarLevel, cupSize, toppings, iceLevel);
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("message", "已添加到购物车");
            return ResponseEntity.ok(result);
        } catch (RuntimeException e) {
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(result);
        }
    }

    @PutMapping("/{userId}/update")
    public ResponseEntity<Map<String, Object>> updateQuantity(
            @PathVariable Long userId,
            @RequestParam Long productId,
            @RequestParam Integer quantity) {
        try {
            cartService.updateQuantity(userId, productId, quantity);
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("message", "数量已更新");
            return ResponseEntity.ok(result);
        } catch (RuntimeException e) {
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(result);
        }
    }

    @DeleteMapping("/{userId}/remove")
    public ResponseEntity<Map<String, Object>> removeFromCart(
            @PathVariable Long userId,
            @RequestParam Long productId) {
        try {
            cartService.removeFromCart(userId, productId);
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("message", "已从购物车移除");
            return ResponseEntity.ok(result);
        } catch (RuntimeException e) {
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(result);
        }
    }

    @DeleteMapping("/{userId}/clear")
    public ResponseEntity<Map<String, Object>> clearCart(@PathVariable Long userId) {
        try {
            cartService.clearCart(userId);
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("message", "购物车已清空");
            return ResponseEntity.ok(result);
        } catch (RuntimeException e) {
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(result);
        }
    }
}

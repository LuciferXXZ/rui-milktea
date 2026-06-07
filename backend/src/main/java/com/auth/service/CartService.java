package com.auth.service;

import com.auth.dto.CartDTO;
import com.auth.dto.CartItemDTO;
import com.auth.entity.Cart;
import com.auth.entity.CartItem;
import com.auth.entity.Product;
import com.auth.entity.User;
import com.auth.mapper.CartItemMapper;
import com.auth.mapper.CartMapper;
import com.auth.mapper.ProductMapper;
import com.auth.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
public class CartService {

    @Autowired
    private CartMapper cartMapper;

    @Autowired
    private CartItemMapper cartItemMapper;

    @Autowired
    private ProductMapper productMapper;

    @Autowired
    private UserMapper userMapper;

    public CartDTO getCartByUserId(Long userId) {
        Cart cart = getOrCreateCart(userId);
        List<CartItem> cartItems = cartItemMapper.selectByCartId(cart.getId());
        cart.setCartItems(cartItems);

        User user = userMapper.selectById(userId);

        CartDTO dto = new CartDTO();
        dto.setId(cart.getId());
        dto.setUserId(userId);
        dto.setUsername(user != null ? user.getUsername() : null);

        List<CartItemDTO> itemDTOs = new ArrayList<>();
        BigDecimal totalPrice = BigDecimal.ZERO;
        int totalQuantity = 0;

        for (CartItem item : cartItems) {
            CartItemDTO itemDTO = new CartItemDTO();
            itemDTO.setId(item.getId());
            itemDTO.setProductId(item.getProductId());
            itemDTO.setProductName(item.getProductName());
            itemDTO.setProductEmoji(item.getProductEmoji());
            itemDTO.setProductPrice(item.getProductPrice());
            itemDTO.setQuantity(item.getQuantity());
            itemDTO.setSugarLevel(item.getSugarLevel());
            itemDTO.setCupSize(item.getCupSize());
            itemDTO.setToppings(item.getToppings());
            itemDTO.setIceLevel(item.getIceLevel());
            BigDecimal itemTotal = item.getProductPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
            itemDTO.setItemTotalPrice(itemTotal);
            itemDTOs.add(itemDTO);

            totalPrice = totalPrice.add(itemTotal);
            totalQuantity += item.getQuantity();
        }

        dto.setCartItems(itemDTOs);
        dto.setTotalPrice(totalPrice);
        dto.setTotalQuantity(totalQuantity);

        return dto;
    }

    @Transactional
    public void addToCart(Long userId, Long productId, Integer quantity,
                          String sugarLevel, String cupSize, String toppings, String iceLevel) {
        if (quantity == null || quantity <= 0) {
            throw new RuntimeException("数量必须大于0");
        }

        Product product = productMapper.selectById(productId);
        if (product == null) {
            throw new RuntimeException("商品不存在");
        }
        if (product.getIsAvailable() == null || product.getIsAvailable() == 0) {
            throw new RuntimeException("商品已下架");
        }

        Cart cart = getOrCreateCart(userId);
        List<CartItem> existingItems = cartItemMapper.selectByCartId(cart.getId());

        CartItem existingItem = null;
        for (CartItem item : existingItems) {
            if (item.getProductId().equals(productId)) {
                existingItem = item;
                break;
            }
        }

        if (existingItem != null) {
            existingItem.setQuantity(existingItem.getQuantity() + quantity);
            if (sugarLevel != null) existingItem.setSugarLevel(sugarLevel);
            if (cupSize != null) existingItem.setCupSize(cupSize);
            if (toppings != null) existingItem.setToppings(toppings);
            if (iceLevel != null) existingItem.setIceLevel(iceLevel);
            cartItemMapper.updateById(existingItem);
        } else {
            CartItem cartItem = new CartItem();
            cartItem.setCartId(cart.getId());
            cartItem.setProductId(product.getId());
            cartItem.setProductName(product.getName());
            cartItem.setProductPrice(product.getPrice());
            cartItem.setProductEmoji(product.getEmoji());
            cartItem.setQuantity(quantity);
            cartItem.setSugarLevel(sugarLevel);
            cartItem.setCupSize(cupSize);
            cartItem.setToppings(toppings);
            cartItem.setIceLevel(iceLevel);
            cartItemMapper.insert(cartItem);
        }
    }

    @Transactional
    public void updateQuantity(Long userId, Long productId, Integer quantity) {
        if (quantity == null || quantity <= 0) {
            throw new RuntimeException("数量必须大于0");
        }

        Cart cart = getOrCreateCart(userId);
        List<CartItem> items = cartItemMapper.selectByCartId(cart.getId());

        boolean found = false;
        for (CartItem item : items) {
            if (item.getProductId().equals(productId)) {
                item.setQuantity(quantity);
                cartItemMapper.updateById(item);
                found = true;
                break;
            }
        }

        if (!found) {
            throw new RuntimeException("购物车中没有该商品");
        }
    }

    @Transactional
    public void removeFromCart(Long userId, Long productId) {
        Cart cart = getOrCreateCart(userId);
        cartItemMapper.deleteByCartAndProduct(cart.getId(), productId);
    }

    @Transactional
    public void clearCart(Long userId) {
        Cart cart = getOrCreateCart(userId);
        cartItemMapper.deleteByCartId(cart.getId());
    }

    private Cart getOrCreateCart(Long userId) {
        Cart cart = cartMapper.selectByUserId(userId);
        if (cart == null) {
            cart = new Cart();
            cart.setUserId(userId);
            cart.setTotalPrice(BigDecimal.ZERO);
            cartMapper.insert(cart);
        }
        return cart;
    }
}

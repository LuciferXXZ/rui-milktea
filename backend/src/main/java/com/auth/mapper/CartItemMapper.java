package com.auth.mapper;

import com.auth.entity.CartItem;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface CartItemMapper extends BaseMapper<CartItem> {

    @Select("SELECT * FROM cart_items WHERE cart_id = #{cartId}")
    List<CartItem> selectByCartId(Long cartId);

    @Delete("DELETE FROM cart_items WHERE cart_id = #{cartId} AND product_id = #{productId}")
    int deleteByCartAndProduct(@Param("cartId") Long cartId, @Param("productId") Long productId);

    @Delete("DELETE FROM cart_items WHERE cart_id = #{cartId}")
    int deleteByCartId(Long cartId);
}

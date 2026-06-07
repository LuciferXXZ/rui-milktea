package com.auth.mapper;

import com.auth.entity.Cart;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface CartMapper extends BaseMapper<Cart> {

    @Select("SELECT * FROM carts WHERE user_id = #{userId}")
    Cart selectByUserId(Long userId);
}

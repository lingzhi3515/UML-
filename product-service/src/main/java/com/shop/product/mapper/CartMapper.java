package com.shop.product.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.shop.product.entity.Cart;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 购物车Mapper接口
 */
@Mapper
public interface CartMapper extends BaseMapper<Cart> {

    /**
     * 根据用户ID查询购物车列表（包含商品信息）
     * @param userId 用户ID
     * @return 购物车列表
     */
    List<Cart> selectCartByUserId(@Param("userId") Long userId);

    /**
     * 根据用户ID和商品ID查询购物车项
     * @param userId 用户ID
     * @param productId 商品ID
     * @return 购物车项
     */
    Cart selectByUserIdAndProductId(@Param("userId") Long userId,
                                    @Param("productId") Long productId);

    /**
     * 删除用户的购物车项
     * @param userId 用户ID
     * @param cartId 购物车ID
     * @return 影响行数
     */
    int deleteUserCart(@Param("userId") Long userId,
                       @Param("cartId") Long cartId);
}
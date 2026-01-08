package com.shop.product.service;

import com.shop.product.dto.CartDTO;
import com.shop.product.dto.CartVO;

import java.util.List;

/**
 * 购物车服务接口
 */
public interface CartService {

    /**
     * 添加商品到购物车
     * @param cartDTO 购物车DTO
     * @return 是否成功
     */
    boolean addToCart(CartDTO cartDTO);

    /**
     * 获取用户的购物车列表
     * @param userId 用户ID
     * @return 购物车列表
     */
    List<CartVO> getCartList(Long userId);

    /**
     * 从购物车删除商品
     * @param userId 用户ID
     * @param cartId 购物车ID
     * @return 是否成功
     */
    boolean removeFromCart(Long userId, Long cartId);

    /**
     * 清空用户的购物车
     * @param userId 用户ID
     * @return 是否成功
     */
    boolean clearCart(Long userId);

    /**
     * 更新购物车商品数量
     * @param userId 用户ID
     * @param cartId 购物车ID
     * @param num 新的数量
     * @return 是否成功
     */
    boolean updateCartItem(Long userId, Long cartId, Integer num);
}
package com.shop.product.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 购物车视图对象
 */
@Data
public class CartVO {

    private Long id;
    private Long userId;
    private Long productId;
    private String productName;
    private BigDecimal price;
    private Integer num;

    /**
     * 总价（计算属性）
     */
    public BigDecimal getTotalPrice() {
        if (price == null || num == null) {
            return BigDecimal.ZERO;
        }
        return price.multiply(BigDecimal.valueOf(num));
    }

    /**
     * 转换实体为VO
     */
    public static CartVO fromEntity(com.shop.product.entity.Cart cart) {
        if (cart == null) {
            return null;
        }

        CartVO vo = new CartVO();
        vo.setId(cart.getId());
        vo.setUserId(cart.getUserId());
        vo.setProductId(cart.getProductId());
        vo.setProductName(cart.getProductName());
        vo.setPrice(cart.getPrice());
        vo.setNum(cart.getNum());
        return vo;
    }
}
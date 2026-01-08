package com.shop.product.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 商品视图对象
 */
@Data
public class ProductVO {

    private Long id;
    private String name;
    private String description;
    private BigDecimal price;
    private Integer stock;
    private String image;

    /**
     * 转换实体为VO
     */
    public static ProductVO fromEntity(com.shop.product.entity.Product product) {
        if (product == null) {
            return null;
        }

        ProductVO vo = new ProductVO();
        vo.setId(product.getId());
        vo.setName(product.getName());
        vo.setDescription(product.getDescription());
        vo.setPrice(product.getPrice());
        vo.setStock(product.getStock());
        vo.setImage(product.getImage());
        return vo;
    }
}
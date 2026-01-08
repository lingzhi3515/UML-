package com.shop.product.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shop.product.dto.ProductVO;
import com.shop.product.entity.Product;

import java.util.List;

/**
 * 商品服务接口
 */
public interface ProductService {

    /**
     * 获取所有商品列表
     * @return 商品列表
     */
    List<ProductVO> getAllProducts();

    /**
     * 分页获取商品列表
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @return 分页商品列表
     */
    Page<ProductVO> getProductsByPage(Integer pageNum, Integer pageSize);

    /**
     * 根据ID获取商品详情
     * @param id 商品ID
     * @return 商品详情
     */
    ProductVO getProductById(Long id);

    /**
     * 根据ID获取商品实体
     * @param id 商品ID
     * @return 商品实体
     */
    Product getProductEntityById(Long id);

    /**
     * 扣减商品库存
     * @param productId 商品ID
     * @param quantity 扣减数量
     * @return 是否成功
     */
    boolean reduceStock(Long productId, Integer quantity);
}
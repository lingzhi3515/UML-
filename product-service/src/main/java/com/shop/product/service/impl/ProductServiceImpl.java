package com.shop.product.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shop.product.dto.ProductVO;
import com.shop.product.entity.Product;
import com.shop.product.mapper.ProductMapper;
import com.shop.product.service.ProductService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 商品服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductMapper productMapper;

    @Override
    public List<ProductVO> getAllProducts() {
        QueryWrapper<Product> queryWrapper = new QueryWrapper<>();
        queryWrapper.orderByDesc("id");

        List<Product> products = productMapper.selectList(queryWrapper);

        return products.stream()
                .map(ProductVO::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    public Page<ProductVO> getProductsByPage(Integer pageNum, Integer pageSize) {
        Page<Product> page = new Page<>(pageNum, pageSize);
        QueryWrapper<Product> queryWrapper = new QueryWrapper<>();
        queryWrapper.orderByDesc("id");

        Page<Product> productPage = productMapper.selectPage(page, queryWrapper);

        // 转换为VO
        Page<ProductVO> voPage = new Page<>(productPage.getCurrent(),
                productPage.getSize(),
                productPage.getTotal());
        voPage.setRecords(productPage.getRecords().stream()
                .map(ProductVO::fromEntity)
                .collect(Collectors.toList()));

        return voPage;
    }

    @Override
    public ProductVO getProductById(Long id) {
        Product product = productMapper.selectById(id);
        return ProductVO.fromEntity(product);
    }

    @Override
    public Product getProductEntityById(Long id) {
        return productMapper.selectById(id);
    }

    @Override
    @Transactional
    public boolean reduceStock(Long productId, Integer quantity) {
        Product product = productMapper.selectById(productId);

        if (product == null) {
            log.error("商品不存在: {}", productId);
            return false;
        }

        if (product.getStock() < quantity) {
            log.error("商品库存不足: 商品ID={}, 当前库存={}, 需要数量={}",
                    productId, product.getStock(), quantity);
            return false;
        }

        // 扣减库存
        product.setStock(product.getStock() - quantity);
        int result = productMapper.updateById(product);

        return result > 0;
    }
}
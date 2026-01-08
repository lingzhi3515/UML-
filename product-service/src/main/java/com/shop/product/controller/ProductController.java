package com.shop.product.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shop.product.dto.ProductVO;
import com.shop.product.dto.Result;
import com.shop.product.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 商品控制器
 */
@RestController
@RequestMapping("/api/product")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    /**
     * 获取所有商品列表
     */
    @GetMapping("/list")
    public Result<List<ProductVO>> getAllProducts() {
        List<ProductVO> products = productService.getAllProducts();
        return Result.success(products);
    }

    /**
     * 分页获取商品列表
     */
    @GetMapping("/page")
    public Result<Page<ProductVO>> getProductsByPage(
            @RequestParam(value = "page", defaultValue = "1") Integer pageNum,
            @RequestParam(value = "size", defaultValue = "10") Integer pageSize) {

        Page<ProductVO> page = productService.getProductsByPage(pageNum, pageSize);
        return Result.success(page);
    }

    /**
     * 获取商品详情
     */
    @GetMapping("/{id}")
    public Result<ProductVO> getProductById(@PathVariable Long id) {
        ProductVO product = productService.getProductById(id);

        if (product == null) {
            return Result.error(404, "商品不存在");
        }

        return Result.success(product);
    }

    /**
     * 健康检查接口
     */
    @GetMapping("/health")
    public Result<String> health() {
        return Result.success("Product Service is running!");
    }
}
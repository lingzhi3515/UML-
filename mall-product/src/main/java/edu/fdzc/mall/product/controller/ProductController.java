package edu.fdzc.mall.product.controller;

import edu.fdzc.common.annotation.RequiresRole;
import edu.fdzc.common.constants.RoleConstants;
import edu.fdzc.common.entity.Result;
import edu.fdzc.mall.product.entity.Product;
import edu.fdzc.mall.product.service.ProductService;
import edu.fdzc.mall.product.service.UserInfoService; // 导入接口
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/product")
public class ProductController {

    private final ProductService productService;
    private final UserInfoService userInfoService; // 注入接口

    /**
     * 商品列表（公开接口）
     */
    @GetMapping("/list")
    public Result<List<Product>> getAllProducts() {
        try {
            List<Product> products = productService.getAllProducts();
            return Result.success(products);
        } catch (Exception e) {
            log.error("查询商品列表失败", e);
            return Result.error("查询失败: " + e.getMessage());
        }
    }

    /**
     * 根据商品ID查询商品（公开接口）
     */
    @GetMapping("/{id}")
    public Result<Product> getProductById(@PathVariable Long id) {
        try {
            Product product = productService.getProductById(id);
            return product == null ? Result.error("商品不存在") : Result.success(product);
        } catch (Exception e) {
            log.error("查询商品失败, id={}", id, e);
            return Result.error("查询失败: " + e.getMessage());
        }
    }

    /**
     * 添加商品（商家和管理员）
     */
    @PostMapping("/add")
    @RequiresRole({RoleConstants.MERCHANT, RoleConstants.ADMIN})
    public Result<Boolean> addProduct(@RequestBody Product product) {
        try {
            // 使用接口获取用户信息
            if (!userInfoService.isLoggedIn()) {
                return Result.error("用户未登录");
            }

            Long userId = userInfoService.getCurrentUserId();
            String userRole = userInfoService.getCurrentUserRole();

            log.info("用户{}（角色{}）尝试添加商品", userId, userRole);

            // 商家只能添加自己的商品
            if (RoleConstants.MERCHANT.equals(userRole)) {
                product.setMerchantId(userId);
                log.info("商家{}设置商品商户ID为{}", userId, userId);
            }

            // 验证必要字段
            if (product.getName() == null || product.getName().trim().isEmpty()) {
                return Result.error("商品名称不能为空");
            }
            if (product.getPrice() == null || product.getPrice().compareTo(java.math.BigDecimal.ZERO) <= 0) {
                return Result.error("商品价格必须大于0");
            }

            boolean success = productService.addProduct(product);
            return success ? Result.success(true) : Result.error("添加失败");
        } catch (RuntimeException e) {
            log.error("添加商品业务异常", e);
            return Result.error(e.getMessage());
        } catch (Exception e) {
            log.error("添加商品系统异常", e);
            return Result.error("添加失败: " + e.getMessage());
        }
    }

    /**
     * 更新商品（商家和管理员）
     */
    @PutMapping("/update/{id}")
    @RequiresRole({RoleConstants.MERCHANT, RoleConstants.ADMIN})
    public Result<Boolean> updateProduct(@PathVariable Long id, @RequestBody Product product) {
        try {
            if (!userInfoService.isLoggedIn()) {
                return Result.error("用户未登录");
            }

            Long userId = userInfoService.getCurrentUserId();
            String userRole = userInfoService.getCurrentUserRole();

            // 商家只能更新自己的商品
            if (RoleConstants.MERCHANT.equals(userRole)) {
                // 需要先检查商品是否属于该商家
                Product existingProduct = productService.getProductById(id);
                if (existingProduct == null) {
                    return Result.error("商品不存在");
                }
                if (!existingProduct.getMerchantId().equals(userId)) {
                    return Result.error("无权更新此商品");
                }
            }

            product.setId(id);
            boolean success = productService.updateProduct(product);
            return success ? Result.success(true) : Result.error("更新失败");
        } catch (Exception e) {
            log.error("更新商品失败, id={}", id, e);
            return Result.error("更新失败: " + e.getMessage());
        }
    }

    /**
     * 删除商品（管理员）
     */
    @DeleteMapping("/delete/{id}")
    @RequiresRole(RoleConstants.ADMIN)
    public Result<Boolean> deleteProduct(@PathVariable Long id) {
        try {
            boolean success = productService.deleteProduct(id);
            return success ? Result.success(true) : Result.error("删除失败");
        } catch (Exception e) {
            log.error("删除商品失败, id={}", id, e);
            return Result.error("删除失败: " + e.getMessage());
        }
    }
}
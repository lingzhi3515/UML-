package edu.fdzc.mall.user.controller;

import edu.fdzc.common.entity.Result;
import edu.fdzc.mall.product.entity.Product;
import edu.fdzc.mall.product.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpSession;
import java.util.List;

@RestController
@RequestMapping("/merchant")
@RequiredArgsConstructor
public class MerchantController {

    private final ProductService productService;

    /**
     * 商家查看自己的商品
     */
    @GetMapping("/products")
    public Result<List<Product>> getMyProducts(HttpSession session) {
        try {
            // 假设session中存了商家ID
            Long merchantId = (Long) session.getAttribute("merchantId");
            if (merchantId == null) {
                return Result.error("请先登录");
            }

            List<Product> products = productService.getProductsByMerchant(merchantId);
            return Result.success(products);
        } catch (Exception e) {
            return Result.error("查询失败");
        }
    }

    /**
     * 商家添加商品
     */
    @PostMapping("/products")
    public Result<String> addProduct(@RequestBody Product product,
                                     HttpSession session) {
        try {
            Long merchantId = (Long) session.getAttribute("merchantId");
            if (merchantId == null) {
                return Result.error("请先登录");
            }

            // 简单验证
            if (product.getName() == null || product.getName().trim().isEmpty()) {
                return Result.error("商品名称不能为空");
            }

            // 设置商家ID和默认值
            product.setMerchantId(merchantId);
            if (product.getStatus() == null) {
                product.setStatus(1); // 默认上架
            }

            boolean success = productService.addProduct(product);
            return success ? Result.success("添加成功") : Result.error("添加失败");
        } catch (Exception e) {
            return Result.error("添加失败");
        }
    }

    /**
     * 商家修改商品
     */
    @PutMapping("/products/{id}")
    public Result<String> updateProduct(@PathVariable Long id,
                                        @RequestBody Product product,
                                        HttpSession session) {
        try {
            Long merchantId = (Long) session.getAttribute("merchantId");
            if (merchantId == null) {
                return Result.error("请先登录");
            }

            // 验证商品是否属于该商家
            if (!productService.isProductBelongToMerchant(id, merchantId)) {
                return Result.error("无权修改此商品");
            }

            product.setId(id);
            boolean success = productService.updateProduct(product);
            return success ? Result.success("修改成功") : Result.error("修改失败");
        } catch (Exception e) {
            return Result.error("修改失败");
        }
    }

    /**
     * 商家删除商品（下架）
     */
    @DeleteMapping("/products/{id}")
    public Result<String> deleteProduct(@PathVariable Long id,
                                        HttpSession session) {
        try {
            Long merchantId = (Long) session.getAttribute("merchantId");
            if (merchantId == null) {
                return Result.error("请先登录");
            }

            // 验证商品是否属于该商家
            if (!productService.isProductBelongToMerchant(id, merchantId)) {
                return Result.error("无权删除此商品");
            }

            // 简单逻辑删除：设置状态为0（下架）
            Product product = new Product();
            product.setId(id);
            product.setStatus(0);

            boolean success = productService.updateProduct(product);
            return success ? Result.success("已下架") : Result.error("删除失败");
        } catch (Exception e) {
            return Result.error("删除失败");
        }
    }
}
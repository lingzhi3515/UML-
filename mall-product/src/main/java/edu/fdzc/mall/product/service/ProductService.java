package edu.fdzc.mall.product.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import edu.fdzc.mall.product.entity.Product;
import edu.fdzc.mall.product.mapper.ProductMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductMapper productMapper;

    /**
     * 查询所有商品
     */
    public List<Product> getAllProducts() {
        return productMapper.selectList(null);
    }

    /**
     * 根据ID查询商品
     */
    public Product getProductById(long id) {
        return productMapper.selectById(id);
    }

    /**
     * 新增商品
     */
    public boolean addProduct(Product product) {
        // 1. 数据验证
        if (product == null) {
            throw new RuntimeException("商品信息不能为空");
        }
        if (product.getName() == null || product.getName().trim().isEmpty()) {
            throw new RuntimeException("商品名称不能为空");
        }
        if (product.getPrice() == null || product.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("商品价格必须大于0");
        }

        // 2. 设置默认值
        if (product.getStock() == null) {
            product.setStock(0);
        }
        if (product.getStatus() == null) {
            product.setStatus(1);
        }

        // 3. 插入数据库
        int result = productMapper.insert(product);
        return result > 0;
    }

    /**
     * 更新商品信息
     */
    public boolean updateProduct(Product product) {
        if (product == null || product.getId() == null) {
            throw new RuntimeException("商品ID不能为空");
        }

        Product existProduct = productMapper.selectById(product.getId());
        if (existProduct == null) {
            throw new RuntimeException("商品不存在");
        }

        int result = productMapper.updateById(product);
        return result > 0;
    }

    /**
     * 删除商品
     */
    public boolean deleteProduct(Long id) {
        if (id == null) {
            throw new RuntimeException("商品ID不能为空");
        }

        int result = productMapper.deleteById(id);
        return result > 0;
    }
    /**
     * 根据商家ID查询商品
     */

    // ============= 新增的方法（MerchantController 需要） =============

    /**
     * 根据商家ID查询商品
     */
    public List<Product> getProductsByMerchant(Long merchantId) {
        LambdaQueryWrapper<Product> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Product::getMerchantId, merchantId);
        queryWrapper.orderByDesc(Product::getId);
        return productMapper.selectList(queryWrapper);
    }

    /**
     * 验证商品是否属于该商家
     */
    public boolean isProductBelongToMerchant(Long productId, Long merchantId) {
        Product product = productMapper.selectById(productId);
        if (product == null) {
            return false;
        }
        return merchantId.equals(product.getMerchantId());
    }
}
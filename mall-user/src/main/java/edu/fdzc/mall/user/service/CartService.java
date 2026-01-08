package edu.fdzc.mall.user.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import edu.fdzc.mall.user.entity.Cart;
import edu.fdzc.mall.user.mapper.CartMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class CartService {

    private final CartMapper cartMapper;

    // 获取用户的购物车列表
    public List<Cart> getCartByUserId(long userId) {
        QueryWrapper<Cart> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId);
        return cartMapper.selectList(queryWrapper);
    }

    // 添加商品到购物车 - 修复完整版
    @Transactional(rollbackFor = Exception.class)  // 添加事务注解
    public boolean addCart(Cart cart) {
        log.info("=== 开始添加购物车 ===");
        log.info("参数: userId={}, productId={}, num={}",
                cart.getUserId(), cart.getProductId(), cart.getNum());

        try {
            // 1. 参数验证
            if (cart.getUserId() == null || cart.getProductId() == null) {
                log.error("参数错误: userId或productId为空");
                return false;
            }

            if (cart.getNum() == null || cart.getNum() <= 0) {
                cart.setNum(1);
                log.info("设置默认数量: 1");
            }

            // 2. 补充必填字段
            if (cart.getProductName() == null) {
                cart.setProductName("商品" + cart.getProductId());
            }
            if (cart.getPrice() == null) {
                cart.setPrice(BigDecimal.ZERO);
            }

            // 3. 构建查询条件 - 使用准确的字段名
            QueryWrapper<Cart> queryWrapper = new QueryWrapper<>();

            // 重要：检查数据库实际字段名
            // 如果数据库是 user_id 和 product_id（小写下划线）
            queryWrapper.eq("user_id", cart.getUserId())
                    .eq("product_id", cart.getProductId());

            // 或者如果是 userId 和 productId（驼峰）
            // queryWrapper.eq("userId", cart.getUserId())
            //            .eq("productId", cart.getProductId());

            log.info("查询条件: {}", queryWrapper.getCustomSqlSegment());

            // 4. 执行查询
            List<Cart> existingCarts = cartMapper.selectList(queryWrapper);
            log.info("查询结果: 找到 {} 条记录", existingCarts.size());

            if (existingCarts.isEmpty()) {
                // 5. 没有记录，新增
                log.info("执行新增操作");
                int insertResult = cartMapper.insert(cart);
                boolean success = insertResult > 0;
                log.info("新增结果: {} (影响行数: {})", success, insertResult);
                return success;

            } else {
                // 6. 有记录，进行合并
                log.info("执行合并操作");

                // 6.1 取第一条记录
                Cart mainCart = existingCarts.get(0);
                log.info("主记录ID: {}, 当前数量: {}", mainCart.getId(), mainCart.getNum());

                // 6.2 计算总数量
                int totalNum = mainCart.getNum() + cart.getNum();
                log.info("基础计算: {} + {} = {}", mainCart.getNum(), cart.getNum(), totalNum);

                // 6.3 累加其他重复记录
                if (existingCarts.size() > 1) {
                    log.info("发现 {} 条重复记录，进行累加", existingCarts.size() - 1);
                    for (int i = 1; i < existingCarts.size(); i++) {
                        Cart duplicate = existingCarts.get(i);
                        totalNum += duplicate.getNum();
                        log.info("累加记录{}: ID={}, 数量={}, 累计={}",
                                i, duplicate.getId(), duplicate.getNum(), totalNum);
                    }
                }

                log.info("最终总数量: {}", totalNum);

                // 6.4 更新主记录
                mainCart.setNum(totalNum);
                int updateResult = cartMapper.updateById(mainCart);
                boolean updateSuccess = updateResult > 0;
                log.info("更新主记录: {} (影响行数: {})", updateSuccess, updateResult);

                // 6.5 删除其他重复记录
                if (existingCarts.size() > 1 && updateSuccess) {
                    log.info("开始删除 {} 条重复记录", existingCarts.size() - 1);
                    for (int i = 1; i < existingCarts.size(); i++) {
                        Long deleteId = existingCarts.get(i).getId();
                        int deleteResult = cartMapper.deleteById(deleteId);
                        log.info("删除记录ID={}: {}", deleteId, deleteResult > 0 ? "成功" : "失败");
                    }
                }

                return updateSuccess;
            }

        } catch (Exception e) {
            log.error("添加购物车异常", e);
            // 事务会自动回滚
            throw new RuntimeException("添加购物车失败", e); // 抛出异常让事务回滚
        }
    }
    // 删除购物车商品
    // 删除购物车商品 - 确保正确
    public boolean deleteCart(long id) {
        log.info("CartService.deleteCart() 被调用, ID: {}", id);

        try {
            // 方法1: 直接删除
            int result = cartMapper.deleteById(id);
            log.info("删除结果: 影响行数 = {}", result);
            return result > 0;

        } catch (Exception e) {
            log.error("删除购物车商品异常, ID: {}", id, e);
            return false;
        }
    }
    public List<Cart> getAllCarts() {
        return cartMapper.selectList(null); // 查询所有
    }
    public Cart getCartById(Long id) {
        if (id == null || id <= 0) {
            log.warn("查询购物车失败：ID不能为空或小于等于0，ID={}", id);
            return null;
        }

        try {
            // 直接使用 selectById，不要用 selectOne
            Cart cart = cartMapper.selectById(id);
            if (cart == null) {
                log.info("购物车商品不存在，ID={}", id);
            } else {
                log.debug("查询到购物车商品，ID={}, 商品ID={}, 数量={}",
                        id, cart.getProductId(), cart.getNum());
            }
            return cart;
        } catch (Exception e) {
            log.error("查询购物车商品异常，ID={}", id, e);
            return null;
        }
    }

    /**
     * 更新购物车商品数量（使用正确的字段名 num）
     * @param id 购物车ID
     * @param num 新的数量
     * @return 是否更新成功
     */
    public boolean updateCartNum(Long id, Integer num) {
        if (id == null || num == null || num <= 0) {
            return false;
        }

        try {
            Cart cart = new Cart();
            cart.setId(id);
            cart.setNum(num);

            return cartMapper.updateById(cart) > 0;
        } catch (Exception e) {
            log.error("更新购物车数量异常", e);
            return false;
        }
    }

    /**
     * 增加购物车商品数量
     * @param id 购物车ID
     * @param addNum 要增加的数量
     * @return 是否更新成功
     */
    public boolean increaseCartNum(Long id, Integer addNum) {
        if (id == null || addNum == null || addNum <= 0) {
            return false;
        }

        try {
            Cart cart = getCartById(id);
            if (cart == null) {
                return false;
            }

            cart.setNum(cart.getNum() + addNum);
            return cartMapper.updateById(cart) > 0;
        } catch (Exception e) {
            log.error("增加购物车商品数量异常，ID={}, 增加数量={}", id, addNum, e);
            return false;
        }
    }

    /**
     * 减少购物车商品数量
     * @param id 购物车ID
     * @param minusNum 要减少的数量
     * @return 是否更新成功，如果减少后数量<=0会删除该商品
     */
    public boolean decreaseCartNum(Long id, Integer minusNum) {
        if (id == null || minusNum == null || minusNum <= 0) {
            return false;
        }

        try {
            Cart cart = getCartById(id);
            if (cart == null) {
                return false;
            }

            int newNum = cart.getNum() - minusNum;
            if (newNum <= 0) {
                // 数量为0或负数，删除该商品
                return cartMapper.deleteById(id) > 0;
            } else {
                cart.setNum(newNum);
                return cartMapper.updateById(cart) > 0;
            }
        } catch (Exception e) {
            log.error("减少购物车商品数量异常，ID={}, 减少数量={}", id, minusNum, e);
            return false;
        }
    }

    /**
     * 清空用户购物车
     * @param userId 用户ID
     * @return 是否清空成功
     */
    public boolean clearUserCart(Long userId) {
        if (userId == null) {
            return false;
        }

        try {
            QueryWrapper<Cart> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("user_id", userId);
            int deleted = cartMapper.delete(queryWrapper);
            log.info("清空用户{}购物车，删除了{}件商品", userId, deleted);
            return deleted > 0;
        } catch (Exception e) {
            log.error("清空购物车异常，用户ID={}", userId, e);
            return false;
        }
    }

    /**
     * 计算购物车总价
     * @param userId 用户ID
     * @return 购物车总价
     */
    public BigDecimal calculateTotalPrice(Long userId) {
        if (userId == null) {
            return BigDecimal.ZERO;
        }

        List<Cart> carts = getCartByUserId(userId);
        BigDecimal total = BigDecimal.ZERO;

        for (Cart cart : carts) {
            if (cart.getPrice() != null && cart.getNum() != null) {
                BigDecimal itemTotal = cart.getPrice().multiply(new BigDecimal(cart.getNum()));
                total = total.add(itemTotal);
            }
        }

        return total;
    }

    public List<Cart> list() {
        return cartMapper.selectList(null); // null 表示无条件查询所有
    }

}
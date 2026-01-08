package edu.fdzc.mall.user.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import edu.fdzc.common.annotation.RequiresRole;
import edu.fdzc.common.constants.RoleConstants;
import edu.fdzc.common.entity.Result;
import edu.fdzc.mall.user.entity.Cart;
import edu.fdzc.mall.user.entity.User;
import edu.fdzc.mall.user.service.CartService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpSession;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    /**
     * 获取用户购物车列表
     */
    @GetMapping("/list")
    @RequiresRole({RoleConstants.USER, RoleConstants.ADMIN, RoleConstants.MERCHANT})
    public Result<List<Cart>> getCartByUserId(@RequestParam Long userId,
                                              HttpSession session) {
        try {
            // 权限验证
            User currentUser = (User) session.getAttribute("currentUser");
            if (currentUser == null) {
                return Result.error("用户未登录");
            }

            // 如果不是管理员，只能查看自己的购物车
            if (!RoleConstants.ADMIN.equals(currentUser.getRole())
                    && !currentUser.getId().equals(userId)) {
                return Result.error("只能查看自己的购物车");
            }

            List<Cart> cartList = cartService.getCartByUserId(userId);
            return Result.success(cartList);
        } catch (Exception e) {
            return Result.error("查询失败: " + e.getMessage());
        }
    }

    /**
     * 添加商品到购物车
     */
    @PostMapping("/add")
    @RequiresRole({RoleConstants.USER, RoleConstants.ADMIN})
    public Result<Boolean> addCart(@RequestBody Cart cart,
                                   HttpSession session) {
        try {
            // 权限验证
            User currentUser = (User) session.getAttribute("currentUser");
            if (currentUser == null) {
                return Result.error("用户未登录");
            }

            // 用户只能添加到自己购物车
            if (!RoleConstants.ADMIN.equals(currentUser.getRole())
                    && !currentUser.getId().equals(cart.getUserId())) {
                return Result.error("只能添加到自己的购物车");
            }

            // 验证必要字段
            if (cart.getUserId() == null) {
                return Result.error("用户ID不能为空");
            }
            if (cart.getProductId() == null) {
                return Result.error("商品ID不能为空");
            }
            if (cart.getNum() == null || cart.getNum() <= 0) {
                return Result.error("商品数量必须大于0");
            }

            boolean success = cartService.addCart(cart);
            return success ? Result.success() : Result.error("添加失败");
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        } catch (Exception e) {
            return Result.error("添加失败: " + e.getMessage());
        }
    }

    /**
     * 更新购物车商品数量
     */
    @PutMapping("/update-num")
    @RequiresRole({RoleConstants.USER, RoleConstants.ADMIN})
    public Result<Boolean> updateCartNum(@RequestBody Map<String, Object> request,
                                         HttpSession session) {
        try {
            // 权限验证
            User currentUser = (User) session.getAttribute("currentUser");
            if (currentUser == null) {
                return Result.error("用户未登录");
            }

            // 获取参数
            Long cartId = Long.valueOf(request.get("id").toString());
            Integer num = Integer.valueOf(request.get("num").toString());

            if (num == null || num <= 0) {
                return Result.error("商品数量必须大于0");
            }

            // 检查购物车商品是否存在
            Cart cart = cartService.getCartById(cartId);
            if (cart == null) {
                return Result.error("购物车商品不存在");
            }

            // 权限验证：管理员可以更新任意用户，普通用户只能更新自己的
            if (!RoleConstants.ADMIN.equals(currentUser.getRole())
                    && !currentUser.getId().equals(cart.getUserId())) {
                return Result.error("只能更新自己购物车的商品");
            }

            boolean success = cartService.updateCartNum(cartId, num);
            return success ? Result.success() : Result.error("更新失败");
        } catch (Exception e) {
            return Result.error("更新失败: " + e.getMessage());
        }
    }

    @GetMapping("/admin/all")
    @RequiresRole(RoleConstants.ADMIN)  // 添加管理员权限注解
    public Result<List<Cart>> getAllCarts(HttpSession session) {
        try {
            User currentUser = (User) session.getAttribute("currentUser");
            if (!RoleConstants.ADMIN.equals(currentUser.getRole())) {
                return Result.error("需要管理员权限");
            }

            // 直接查询所有购物车记录
            QueryWrapper<Cart> queryWrapper = new QueryWrapper<>();
            List<Cart> allCarts = cartService.list();

            return Result.success(allCarts);
        } catch (Exception e) {
            return Result.error("查询失败: " + e.getMessage());
        }
    }

    /**
     * 删除购物车商品
     */
    @DeleteMapping("/{id}")
    @RequiresRole({RoleConstants.USER, RoleConstants.ADMIN})
    public Result<Boolean> deleteCart(@PathVariable Long id,
                                      HttpSession session) {
        System.out.println("=== 调试: 开始删除购物车 ===");
        System.out.println("删除ID: " + id);

        try {
            // 权限验证
            User currentUser = (User) session.getAttribute("currentUser");
            if (currentUser == null) {
                System.out.println("调试: 用户未登录");
                return Result.error("用户未登录");
            }

            System.out.println("调试: 当前用户ID=" + currentUser.getId() +
                    ", 用户名=" + currentUser.getUsername());

            // 检查购物车商品是否存在
            System.out.println("调试: 调用cartService.getCartById(" + id + ")");
            Cart cart = cartService.getCartById(id);
            System.out.println("调试: 查询结果: " + (cart != null ? "找到" : "未找到"));

            if (cart == null) {
                System.out.println("调试: 购物车商品不存在");
                return Result.error("购物车商品不存在");
            }

            System.out.println("调试: 购物车信息 - 用户ID=" + cart.getUserId() +
                    ", 商品ID=" + cart.getProductId() +
                    ", 数量=" + cart.getNum());

            // 用户只能删除自己购物车的商品
            if (!RoleConstants.ADMIN.equals(currentUser.getRole())
                    && !currentUser.getId().equals(cart.getUserId())) {
                System.out.println("调试: 权限不足");
                return Result.error("只能删除自己购物车的商品");
            }

            // 删除购物车记录
            System.out.println("调试: 调用cartService.deleteCart(" + id + ")");
            boolean success = cartService.deleteCart(id);
            System.out.println("调试: 删除结果: " + success);

            return success ? Result.success() : Result.error("删除失败");

        } catch (Exception e) {
            System.out.println("调试: 删除异常: " + e.getMessage());
            e.printStackTrace();
            return Result.error("删除失败: " + e.getMessage());
        }
    }
}
package com.shop.product.controller;

import com.shop.product.dto.CartDTO;
import com.shop.product.dto.CartVO;
import com.shop.product.dto.Result;
import com.shop.product.service.CartService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 购物车控制器
 */
@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    /**
     * 添加商品到购物车
     */
    @PostMapping("/add")
    public Result<String> addToCart(@Valid @RequestBody CartDTO cartDTO) {
        boolean success = cartService.addToCart(cartDTO);

        if (success) {
            return Result.success("添加成功", null);
        } else {
            return Result.error("添加失败，请检查商品库存");
        }
    }

    /**
     * 获取用户的购物车列表
     */
    @GetMapping("/list")
    public Result<List<CartVO>> getCartList(@RequestParam Long userId) {
        List<CartVO> cartList = cartService.getCartList(userId);
        return Result.success(cartList);
    }

    /**
     * 从购物车删除商品
     */
    @DeleteMapping("/remove")
    public Result<String> removeFromCart(@RequestParam Long userId,
                                         @RequestParam Long cartId) {
        boolean success = cartService.removeFromCart(userId, cartId);

        if (success) {
            return Result.success("删除成功", null);
        } else {
            return Result.error("删除失败");
        }
    }

    /**
     * 清空购物车
     */
    @DeleteMapping("/clear")
    public Result<String> clearCart(@RequestParam Long userId) {
        boolean success = cartService.clearCart(userId);

        if (success) {
            return Result.success("购物车已清空", null);
        } else {
            return Result.error("清空失败");
        }
    }

    /**
     * 更新购物车商品数量
     */
    @PutMapping("/update")
    public Result<String> updateCartItem(@RequestParam Long userId,
                                         @RequestParam Long cartId,
                                         @RequestParam Integer num) {
        boolean success = cartService.updateCartItem(userId, cartId, num);

        if (success) {
            return Result.success("更新成功", null);
        } else {
            return Result.error("更新失败，请检查商品库存");
        }
    }
}
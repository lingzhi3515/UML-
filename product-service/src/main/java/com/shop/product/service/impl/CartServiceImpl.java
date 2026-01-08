package com.shop.product.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.shop.product.dto.CartDTO;
import com.shop.product.dto.CartVO;
import com.shop.product.entity.Cart;
import com.shop.product.entity.Product;
import com.shop.product.mapper.CartMapper;
import com.shop.product.service.CartService;
import com.shop.product.service.ProductService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 购物车服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CartServiceImpl implements CartService {

    private final CartMapper cartMapper;
    private final ProductService productService;

    @Override
    @Transactional
    public boolean addToCart(CartDTO cartDTO) {
        // 1. 验证商品是否存在
        Product product = productService.getProductEntityById(cartDTO.getProductId());
        if (product == null) {
            log.error("商品不存在: {}", cartDTO.getProductId());
            return false;
        }

        // 2. 验证库存
        if (product.getStock() < cartDTO.getNum()) {
            log.error("商品库存不足: 商品ID={}, 当前库存={}, 需要数量={}",
                    cartDTO.getProductId(), product.getStock(), cartDTO.getNum());
            return false;
        }

        // 3. 检查购物车是否已有该商品
        Cart existingCart = cartMapper.selectByUserIdAndProductId(
                cartDTO.getUserId(), cartDTO.getProductId());

        if (existingCart != null) {
            // 已有商品，更新数量
            existingCart.setNum(existingCart.getNum() + cartDTO.getNum());
            cartMapper.updateById(existingCart);
        } else {
            // 新商品，添加到购物车
            Cart cart = new Cart();
            cart.setUserId(cartDTO.getUserId());
            cart.setProductId(cartDTO.getProductId());
            cart.setProductName(product.getName());
            cart.setPrice(product.getPrice());
            cart.setNum(cartDTO.getNum());

            cartMapper.insert(cart);
        }

        return true;
    }

    @Override
    public List<CartVO> getCartList(Long userId) {
        List<Cart> cartList = cartMapper.selectCartByUserId(userId);

        return cartList.stream()
                .map(CartVO::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public boolean removeFromCart(Long userId, Long cartId) {
        int result = cartMapper.deleteUserCart(userId, cartId);
        return result > 0;
    }

    @Override
    @Transactional
    public boolean clearCart(Long userId) {
        QueryWrapper<Cart> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId);

        int result = cartMapper.delete(queryWrapper);
        return result > 0;
    }

    @Override
    @Transactional
    public boolean updateCartItem(Long userId, Long cartId, Integer num) {
        if (num <= 0) {
            // 如果数量小于等于0，删除该商品
            return removeFromCart(userId, cartId);
        }

        Cart cart = cartMapper.selectById(cartId);
        if (cart == null || !cart.getUserId().equals(userId)) {
            return false;
        }

        // 检查商品库存
        Product product = productService.getProductEntityById(cart.getProductId());
        if (product == null || product.getStock() < num) {
            return false;
        }

        cart.setNum(num);
        int result = cartMapper.updateById(cart);
        return result > 0;
    }
}
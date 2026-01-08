package edu.fdzc.mall.product.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;

@Data
@TableName("product")
public class Product {
    @TableId(type = IdType.AUTO)
    private Long id;                // 商品id
    private String name;            // 商品名称
    private String description;     // 商品描述
    private BigDecimal price;       // 商品价格
    private Integer stock;          // 库存
    private String image;           // 商品图片
    @TableField("merchant_id")
    private Long merchantId;        // 新增：商家ID（关联user表的id）
    private Integer status;         // 新增：商品状态 1-上架 0-下架
}
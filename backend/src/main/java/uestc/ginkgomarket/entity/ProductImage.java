package uestc.ginkgomarket.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 商品图片实体，对应 product_image 表（一个商品多张图）
 */
@Data
@TableName("product_image")
public class ProductImage {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 所属商品 id */
    private Long productId;

    /** 图片访问路径，如 /upload/xxx.png */
    private String url;

    /** 排序，0 为封面 */
    private Integer sort;

    private LocalDateTime createTime;
}
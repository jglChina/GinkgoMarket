package uestc.ginkgomarket.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 收藏实体，对应 favorite 表
 * 表里有唯一约束 (user_id, product_id)，同一用户同一商品只能收藏一次
 */
@Data
@TableName("favorite")
public class Favorite {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 用户 id */
    private Long userId;

    /** 商品 id */
    private Long productId;

    /** 收藏时间 */
    private LocalDateTime createTime;
}
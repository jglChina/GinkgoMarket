package uestc.ginkgomarket.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 商品分类实体，对应 category 表
 */
@Data
@TableName("category")
public class Category {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 分类名称，如 数码产品、图书教材 */
    private String name;

    /** 排序值，越小越靠前 */
    private Integer sort;

    /** 创建时间 */
    private LocalDateTime createTime;
}
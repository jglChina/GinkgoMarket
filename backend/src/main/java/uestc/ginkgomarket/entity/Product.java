package uestc.ginkgomarket.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 商品实体，对应 product 表
 */
@Data
@TableName("product")
public class Product {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 商品标题 */
    private String title;

    /** 商品描述 */
    private String description;

    /**
     * 售价
     * 金额一律用 BigDecimal，不用 double —— double 有精度问题（0.1 + 0.2 != 0.3）
     * 数据库里是 DECIMAL(10,2)，Java 端就对应 BigDecimal
     */
    private BigDecimal price;

    /** 原价 */
    private BigDecimal originalPrice;

    /** 分类 id */
    private Long categoryId;

    /** 卖家 id */
    private Long sellerId;

    /** 封面图地址 */
    private String coverImage;

    /** 成色：1-全新 2-几乎全新 3-轻微痕迹 4-明显痕迹 */
    private Integer itemCondition;

    /** 交易地点 */
    private String tradeLocation;

    /** 状态：0-待审核 1-在售 2-已售出 3-已下架 4-审核驳回 */
    private Integer status;

    /** 浏览量 */
    private Integer viewCount;

    /** 逻辑删除：0-正常 1-已删除 */
    @TableLogic
    private Integer deleted;

    /** 发布时间 */
    private LocalDateTime createTime;

    /** 更新时间 */
    private LocalDateTime updateTime;
}
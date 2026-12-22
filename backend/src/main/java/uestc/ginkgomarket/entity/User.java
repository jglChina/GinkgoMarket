package uestc.ginkgomarket.entity;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户实体，对应数据库 user 表
 * @TableName 告诉 MyBatis-Plus 这个类映射哪张表
 */
@Data
@TableName("user")
public class User {

    /** 主键，IdType.AUTO 表示使用数据库自增主键，插入后会自动回填 id */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 登录账号 */
    private String username;

    /**
     * 密码密文
     * @JsonIgnore 让 Jackson 序列化时忽略这个字段 —— 接口永远不会把密码返回给前端
     * 这是安全习惯：敏感字段宁可多屏蔽，不要赌前端不出错
     */
    @JsonIgnore
    private String password;

    /** 昵称 */
    private String nickname;

    /** 头像地址 */
    private String avatar;

    /** 手机号 */
    private String phone;

    /** 邮箱 */
    private String email;

    /** 角色：USER-普通用户，ADMIN-管理员 */
    private String role;

    /** 状态：1-正常，0-禁用 */
    private Integer status;

    /** 信用分 */
    private Integer creditScore;

    /**
     * 逻辑删除标记：0-未删除，1-已删除
     * @TableLogic 加上后，MyBatis-Plus 自动在查询/更新时拼接 deleted = 0 条件
     * 删除操作会变成 UPDATE user SET deleted = 1，数据不会真的消失
     */
    @TableLogic
    private Integer deleted;

    /** 创建时间。Java 8 的 LocalDateTime 对应 MySQL 的 DATETIME */
    private LocalDateTime createTime;

    /** 更新时间 */
    private LocalDateTime updateTime;
}

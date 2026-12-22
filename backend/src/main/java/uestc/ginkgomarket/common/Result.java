package uestc.ginkgomarket.common;
import lombok.Data;

/**
 * 统一响应体
 * <T> 是泛型：data 字段的类型由调用方决定
 *   比如 Result<String> 的 data 是字符串，Result<User> 的 data 就是一个用户对象
 * 前端 Axios 拦截器只需要判断一次 code，所有接口都通用
 */
@Data
public class Result<T> {

    /** 业务状态码，200 表示成功 */
    private Integer code;
    /** 提示信息，前端可以直接弹出来给用户看 */
    private String message;
    /** 业务数据，没有数据时是 null */
    private T data;

    /** 构造方法设为 private，强制外部通过下面的静态方法创建，保证格式统一 */
    private Result(Integer code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
    }

    /** 成功，无数据。用于删除、修改这类不需要返回内容的操作 */
    public static <T> Result<T> ok() {
        return new Result<>(ResultCode.SUCCESS.getCode(), ResultCode.SUCCESS.getMessage(), null);
    }

    /** 成功，带数据。用于查询、新增返回主键等 */
    public static <T> Result<T> ok(T data) {
        return new Result<>(ResultCode.SUCCESS.getCode(), ResultCode.SUCCESS.getMessage(), data);
    }

    /** 失败，用预定义状态码 */
    public static <T> Result<T> fail(ResultCode resultCode) {
        return new Result<>(resultCode.getCode(), resultCode.getMessage(), null);
    }

    /** 失败，自定义状态码和提示语。业务校验失败时用，比如"该商品已下架" */
    public static <T> Result<T> fail(Integer code, String message) {
        return new Result<>(code, message, null);
    }
}

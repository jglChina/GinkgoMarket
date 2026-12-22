package uestc.ginkgomarket.common;
/**
 * 业务状态码枚举
 * 用枚举而不是散落的魔法数字（比如到处写 200、401），好处：
 *   1. 状态码和提示语绑在一起，不用每处都写中文
 *   2. 想改提示语只改一处
 *   3. 编辑器能自动补全，不会写错
 */
public enum ResultCode {
    SUCCESS(200, "操作成功"),
    PARAM_ERROR(400, "参数错误"),
    UNAUTHORIZED(401, "未登录或登录已过期"),
    FORBIDDEN(403, "没有操作权限"),
    NOT_FOUND(404, "资源不存在"),
    ERROR(500, "服务器内部错误");

    /** 状态码 */
    private final Integer code;
    /** 提示信息 */
    private final String message;

    ResultCode(Integer code, String message) {
        this.code = code;
        this.message = message;
    }

    public Integer getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }
}

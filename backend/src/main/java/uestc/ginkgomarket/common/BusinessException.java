package uestc.ginkgomarket.common;
import lombok.Getter;

/**
 * 自定义业务异常
 * 业务校验失败时直接 throw，例如"用户名已被占用"
 * 它和系统异常的区别：业务异常是预期内的（用户操作不当），系统异常是意外的（代码 bug）
 */
@Getter
public class BusinessException extends RuntimeException {
    /** 状态码，默认 500，也可以指定成 400 之类 */
    private final Integer code;

    public BusinessException(String message) {
        super(message);
        this.code = ResultCode.ERROR.getCode();
    }

    public BusinessException(ResultCode resultCode) {
        super(resultCode.getMessage());
        this.code = resultCode.getCode();
    }
}

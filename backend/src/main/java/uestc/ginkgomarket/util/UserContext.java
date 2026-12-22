package uestc.ginkgomarket.util;

/**
 * 当前登录用户上下文
 * 用 ThreadLocal 保存本次请求的 userId，一个请求对应一个线程，互不干扰
 */
public class UserContext {

    private static final ThreadLocal<Long> USER_ID = new ThreadLocal<>();

    /** 存入当前请求的 userId（由拦截器调用） */
    public static void setUserId(Long userId) {
        USER_ID.set(userId);
    }

    /** 取出当前请求的 userId（Controller / Service 中调用） */
    public static Long getUserId() {
        return USER_ID.get();
    }

    /** 请求结束时清理，防止线程池复用时串号 */
    public static void clear() {
        USER_ID.remove();
    }
}
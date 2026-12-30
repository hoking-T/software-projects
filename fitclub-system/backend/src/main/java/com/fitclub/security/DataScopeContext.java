package com.fitclub.security;

/** 数据权限上下文：由 DataScopeAspect 写入、finally 清理，防止线程复用串扰 */
public final class DataScopeContext {
    private static final ThreadLocal<Scope> HOLDER = new ThreadLocal<>();

    private DataScopeContext() {}

    public record Scope(Long userId, Long memberId, Long coachId, boolean adminAll) {}

    public static void set(Scope scope) {
        HOLDER.set(scope);
    }

    public static Scope current() {
        return HOLDER.get();
    }

    public static void clear() {
        HOLDER.remove();
    }
}

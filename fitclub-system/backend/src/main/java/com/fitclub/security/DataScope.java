package com.fitclub.security;

import java.lang.annotation.*;

/** 数据权限注解：切面解析当前登录用户的归属范围并写入 DataScopeContext */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface DataScope {
    Type type() default Type.AUTO;

    enum Type {
        AUTO,           // 按角色自动判定
        MEMBER_SELF,    // 会员仅本人
        COACH_STUDENT,  // 教练仅本人学员
        ADMIN_ALL       // 管理员全局
    }
}

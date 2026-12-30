package com.fitclub.module.auth.controller;

import com.fitclub.common.BusinessException;
import com.fitclub.common.ErrorCode;
import com.fitclub.common.Result;
import com.fitclub.security.DataScope;
import com.fitclub.security.DataScopeContext;
import com.fitclub.security.UserContext;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/** 向前端返回当前登录人业务主键，避免前端从列表反推 memberId / coachId */
@RestController
@RequiredArgsConstructor
public class ProfileController {
    @DataScope(type = DataScope.Type.MEMBER_SELF)
    @GetMapping("/api/member/profile")
    public Result<Map<String, Object>> memberProfile() {
        DataScopeContext.Scope scope = DataScopeContext.current();
        if (scope == null || scope.memberId() == null) throw new BusinessException(ErrorCode.FORBIDDEN);
        return Result.ok(Map.of("memberId", scope.memberId(), "username", UserContext.get().username()));
    }

    @DataScope(type = DataScope.Type.COACH_STUDENT)
    @GetMapping("/api/coach/profile")
    public Result<Map<String, Object>> coachProfile() {
        DataScopeContext.Scope scope = DataScopeContext.current();
        if (scope == null || scope.coachId() == null) throw new BusinessException(ErrorCode.FORBIDDEN);
        return Result.ok(Map.of("coachId", scope.coachId(), "username", UserContext.get().username()));
    }
}

package com.fitclub.module.card.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.fitclub.common.BusinessException;
import com.fitclub.common.ErrorCode;
import com.fitclub.common.PageResult;
import com.fitclub.common.Result;
import com.fitclub.module.card.entity.MemberCard;
import com.fitclub.module.card.entity.MemberCardType;
import com.fitclub.module.card.service.CardService;
import com.fitclub.security.DataScope;
import com.fitclub.security.DataScopeContext;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
public class CardController {
    private final CardService cardService;

    @GetMapping("/api/admin/member-card-types")
    public Result<IPage<MemberCardType>> types(@RequestParam(defaultValue="1") long page, @RequestParam(defaultValue="20") long size) {
        return Result.ok(cardService.types(page, size));
    }
    @PostMapping("/api/admin/member-card-types")
    public Result<MemberCardType> saveType(@RequestBody MemberCardType type) {
        return Result.ok(cardService.saveType(type));
    }

    @GetMapping("/api/admin/member-cards")
    public Result<IPage<MemberCard>> adminCards(@RequestParam(required=false) Long memberId,
                                                @RequestParam(defaultValue="1") long page,
                                                @RequestParam(defaultValue="20") long size) {
        return Result.ok(cardService.page(memberId, page, size));
    }
    @PutMapping("/api/admin/member-cards/{id}/freeze")
    public Result<Void> freeze(@PathVariable Long id) { cardService.freeze(id); return Result.ok(); }
    @PutMapping("/api/admin/member-cards/{id}/unfreeze")
    public Result<Void> unfreeze(@PathVariable Long id) { cardService.unfreeze(id); return Result.ok(); }

    /** 会员仅可查看本人会员卡；越权请求 403 FORBIDDEN（对应 TC-05） */
    @DataScope(type = DataScope.Type.MEMBER_SELF)
    @GetMapping("/api/member/cards")
    public Result<PageResult<MemberCard>> myCards(@RequestParam(defaultValue="1") long page,
                                                  @RequestParam(defaultValue="20") long size) {
        DataScopeContext.Scope scope = DataScopeContext.current();
        if (scope == null || scope.memberId() == null) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }
        return Result.ok(PageResult.of(cardService.page(scope.memberId(), page, size), c -> c));
    }
}

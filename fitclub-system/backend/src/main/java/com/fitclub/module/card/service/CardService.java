package com.fitclub.module.card.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.fitclub.module.card.entity.MemberCard;
import com.fitclub.module.card.entity.MemberCardType;
import com.fitclub.module.payment.entity.PaymentOrder;

public interface CardService {
    MemberCard activateByOrder(PaymentOrder order);
    void deductTimesIfNeeded(Long memberId, Long cardId);
    IPage<MemberCard> page(Long memberId, long page, long size);
    IPage<MemberCardType> types(long page, long size);
    MemberCardType saveType(MemberCardType type);
    void freeze(Long cardId);
    void unfreeze(Long cardId);
}

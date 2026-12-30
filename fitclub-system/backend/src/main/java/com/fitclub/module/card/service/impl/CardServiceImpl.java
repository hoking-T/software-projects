package com.fitclub.module.card.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fitclub.common.BusinessException;
import com.fitclub.common.ErrorCode;
import com.fitclub.module.card.entity.MemberCard;
import com.fitclub.module.card.entity.MemberCardType;
import com.fitclub.module.card.mapper.MemberCardMapper;
import com.fitclub.module.card.mapper.MemberCardTypeMapper;
import com.fitclub.module.card.service.CardService;
import com.fitclub.module.payment.entity.PaymentOrder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

/** 对应《系统实现及部署报告》代码 4-6：支付成功事务内自动开卡 */
@Service
@RequiredArgsConstructor
public class CardServiceImpl implements CardService {
    private final MemberCardMapper cardMapper;
    private final MemberCardTypeMapper typeMapper;

    @Override
    @Transactional(propagation = Propagation.MANDATORY, rollbackFor = Exception.class)
    public MemberCard activateByOrder(PaymentOrder order) {
        MemberCard exists = cardMapper.selectByOrderId(order.getOrderId());
        if (exists != null) return exists; // 幂等：同一订单不重复开卡
        MemberCardType type = typeMapper.selectById(order.getCardTypeId());
        LocalDate start = order.getPaidTime() == null ? LocalDate.now() : order.getPaidTime().toLocalDate();
        MemberCard card = new MemberCard();
        card.setCardNo(nextCardNo());
        card.setMemberId(order.getMemberId());
        card.setTypeId(type.getTypeId());
        card.setOrderId(order.getOrderId());
        card.setStartDate(start);
        card.setEndDate(type.calcEndDate(start));
        card.setRemainTimes(type.isTimesCard() ? type.getTotalTimes() : null);
        card.setStatus("ACTIVE");
        cardMapper.insert(card);
        return card;
    }

    @Override
    public void deductTimesIfNeeded(Long memberId, Long cardId) {
        if (cardId != null) {
            cardMapper.deductTimes(cardId);
        } else {
            MemberCard card = cardMapper.selectValidCard(memberId, LocalDate.now());
            if (card != null && card.getRemainTimes() != null) {
                cardMapper.deductTimes(card.getCardId());
            }
        }
    }

    @Override public IPage<MemberCard> page(Long memberId, long page, long size) {
        return cardMapper.selectPage(new Page<>(page, size),
            com.baomidou.mybatisplus.core.toolkit.Wrappers.<MemberCard>lambdaQuery()
                .eq(memberId != null, MemberCard::getMemberId, memberId)
                .orderByDesc(MemberCard::getCardId));
    }

    @Override public IPage<MemberCardType> types(long page, long size) {
        return typeMapper.selectPage(new Page<>(page, size), null);
    }

    @Override public MemberCardType saveType(MemberCardType type) {
        if (type.getPrice() == null || type.getPrice().signum() < 0) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "价格不能为负");
        }
        if (type.getTypeId() == null) typeMapper.insert(type); else typeMapper.updateById(type);
        return type;
    }

    @Override public void freeze(Long cardId) { setStatus(cardId, "FROZEN"); }
    @Override public void unfreeze(Long cardId) { setStatus(cardId, "ACTIVE"); }

    private void setStatus(Long cardId, String status) {
        MemberCard card = cardMapper.selectById(cardId);
        if (card == null) throw new BusinessException(ErrorCode.CARD_INVALID);
        card.setStatus(status);
        cardMapper.updateById(card);
    }

    private String nextCardNo() {
        return "MC" + LocalDate.now().toString().replace("-", "")
                + String.format("%04d", System.currentTimeMillis() % 10000);
    }
}

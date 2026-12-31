package com.fitness.api.controller;

import com.fitness.api.common.BizException;
import com.fitness.api.common.Result;
import com.fitness.api.entity.CardType;
import com.fitness.api.entity.MemberCard;
import com.fitness.api.repository.CardTypeRepository;
import com.fitness.api.repository.MemberCardRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class CardController {
    private final CardTypeRepository cardTypeRepo;
    private final MemberCardRepository memberCardRepo;

    public CardController(CardTypeRepository cardTypeRepo, MemberCardRepository memberCardRepo) {
        this.cardTypeRepo = cardTypeRepo;
        this.memberCardRepo = memberCardRepo;
    }

    @GetMapping("/card-types")
    public Result<List<CardType>> cardTypes() {
        return Result.ok(cardTypeRepo.findAll());
    }

    @GetMapping("/member-cards")
    public Result<List<MemberCard>> memberCards() {
        return Result.ok(memberCardRepo.findAll());
    }

    @PostMapping("/member-cards")
    public Result<MemberCard> createCard(@RequestBody MemberCard c) {
        if (c.getCardNo() == null || c.getCardNo().isBlank()) {
            c.setCardNo("MC-" + System.currentTimeMillis());
        }
        return Result.ok(memberCardRepo.save(c));
    }

    @PutMapping("/member-cards/{id}")
    public Result<MemberCard> updateCard(@PathVariable Long id, @RequestBody MemberCard c) {
        if (!memberCardRepo.existsById(id)) {
            throw new BizException(404, "会员卡不存在");
        }
        c.setId(id);
        return Result.ok(memberCardRepo.save(c));
    }
}

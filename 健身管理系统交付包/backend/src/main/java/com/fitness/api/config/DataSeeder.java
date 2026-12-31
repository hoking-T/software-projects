package com.fitness.api.config;

import com.fitness.api.entity.*;
import com.fitness.api.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** 演示数据初始化：仅在数据为空时写入 */
@Configuration
public class DataSeeder {

    @Bean
    public CommandLineRunner seed(SysUserRepository userRepo, MemberRepository memberRepo,
                                  CoachRepository coachRepo, CardTypeRepository cardRepo,
                                  MemberCardRepository memberCardRepo, BookingRepository bookingRepo,
                                  OrderRepository orderRepo, PasswordEncoder encoder) {
        return args -> {
            if (userRepo.count() > 0) {
                return;
            }

            // 登录账号
            saveUser(userRepo, encoder, "admin", "admin123", "系统管理员", "ADMIN", "13800000001");
            saveUser(userRepo, encoder, "coach", "coach123", "王教练", "COACH", "13800000002");
            saveUser(userRepo, encoder, "member", "member123", "林女士", "MEMBER", "138****5678");

            // 教练
            coachRepo.save(coach("CO1001", "李教练", "力量训练,增肌塑形"));
            coachRepo.save(coach("CO1002", "王教练", "瑜伽,柔韧提升"));
            coachRepo.save(coach("CO1003", "赵教练", "体能训练,减脂"));

            // 卡种
            cardRepo.save(cardType("活力次卡", "COUNT", 199, null, 10));
            cardRepo.save(cardType("畅练月卡", "PERIOD", 399, 30, null));
            cardRepo.save(cardType("活力年卡", "PERIOD", 2999, 365, null));

            // 会员
            memberRepo.save(member("MB10028", "林女士", "138****5678"));
            memberRepo.save(member("MB10029", "陈先生", "138****5679"));
            memberRepo.save(member("MB10030", "周女士", "138****5680"));
            memberRepo.save(member("MB10031", "吴先生", "138****5681"));

            // 会员卡
            memberCardRepo.save(memberCard("MB10028", "活力年卡", "PERIOD", "MC-10028", "ACTIVE",
                    LocalDate.now().minusDays(10), LocalDate.now().plusDays(355), null, null));
            memberCardRepo.save(memberCard("MB10029", "活力次卡", "COUNT", "MC-10029", "ACTIVE",
                    LocalDate.now().minusDays(5), LocalDate.now().plusDays(85), 10, 6));
            memberCardRepo.save(memberCard("MB10030", "畅练月卡", "PERIOD", "MC-10030", "EXPIRED",
                    LocalDate.now().minusDays(40), LocalDate.now().minusDays(10), null, null));
            memberCardRepo.save(memberCard("MB10031", "畅练月卡", "PERIOD", "MC-10031", "ACTIVE",
                    LocalDate.now().minusDays(3), LocalDate.now().plusDays(87), null, null));

            // 预约
            bookingRepo.save(booking("林女士", "李教练", "增肌训练", LocalDateTime.now().withHour(9).withMinute(0).withSecond(0).withNano(0), "BOOKED"));
            bookingRepo.save(booking("陈先生", "王教练", "瑜伽舒展", LocalDateTime.now().withHour(14).withMinute(0).withSecond(0).withNano(0), "BOOKED"));
            bookingRepo.save(booking("周女士", "赵教练", "燃脂单车", LocalDateTime.now().withHour(18).withMinute(30).withSecond(0).withNano(0), "CANCELLED"));

            // 缴费订单
            orderRepo.save(order("ORD2026123001", "林女士", "活力年卡", "2999", "WECHAT"));
            orderRepo.save(order("ORD2026123002", "陈先生", "活力次卡", "199", "WECHAT"));
            orderRepo.save(order("ORD2026122908", "周女士", "畅练月卡", "399", "ALIPAY"));
        };
    }

    private void saveUser(SysUserRepository repo, PasswordEncoder enc,
                          String username, String rawPwd, String realName, String role, String phone) {
        SysUser u = new SysUser();
        u.setUsername(username);
        u.setPassword(enc.encode(rawPwd));
        u.setRealName(realName);
        u.setRole(role);
        u.setPhone(phone);
        u.setStatus("ACTIVE");
        repo.save(u);
    }

    private Coach coach(String no, String name, String specialties) {
        Coach c = new Coach();
        c.setCoachNo(no);
        c.setName(name);
        c.setSpecialties(specialties);
        c.setStatus("ACTIVE");
        return c;
    }

    private CardType cardType(String name, String kind, int price, Integer days, Integer count) {
        CardType c = new CardType();
        c.setName(name);
        c.setCardKind(kind);
        c.setPrice(BigDecimal.valueOf(price));
        c.setValidDays(days);
        c.setTotalCount(count);
        c.setStatus("ACTIVE");
        return c;
    }

    private Member member(String no, String name, String phone) {
        Member m = new Member();
        m.setMemberNo(no);
        m.setName(name);
        m.setPhone(phone);
        m.setStatus("ACTIVE");
        return m;
    }

    private MemberCard memberCard(String memberNo, String typeName, String kind, String cardNo,
                                  String status, LocalDate start, LocalDate end, Integer total, Integer remaining) {
        MemberCard c = new MemberCard();
        c.setMemberNo(memberNo);
        c.setCardTypeName(typeName);
        c.setCardKind(kind);
        c.setCardNo(cardNo);
        c.setStatus(status);
        c.setStartDate(start);
        c.setEndDate(end);
        c.setTotalCount(total);
        c.setRemainingCount(remaining);
        return c;
    }

    private Booking booking(String memberName, String coachName, String item, LocalDateTime start, String status) {
        Booking b = new Booking();
        b.setMemberName(memberName);
        b.setCoachName(coachName);
        b.setItemName(item);
        b.setStartAt(start);
        b.setEndAt(start.plusHours(1));
        b.setStatus(status);
        return b;
    }

    private Order order(String no, String memberName, String cardName, String amount, String method) {
        Order o = new Order();
        o.setOrderNo(no);
        o.setMemberName(memberName);
        o.setCardName(cardName);
        o.setAmount(new BigDecimal(amount));
        o.setPayMethod(method);
        o.setStatus("PAID");
        return o;
    }
}

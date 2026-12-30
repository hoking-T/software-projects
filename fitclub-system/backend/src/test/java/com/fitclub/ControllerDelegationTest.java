package com.fitclub;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fitclub.common.BusinessException;
import com.fitclub.common.ErrorCode;
import com.fitclub.common.PageResult;
import com.fitclub.module.audit.controller.OperationLogController;
import com.fitclub.module.audit.service.OperationLogService;
import com.fitclub.module.auth.controller.ProfileController;
import com.fitclub.module.booking.controller.BookingController;
import com.fitclub.module.booking.entity.Booking;
import com.fitclub.module.booking.service.BookingService;
import com.fitclub.module.card.controller.CardController;
import com.fitclub.module.card.entity.MemberCard;
import com.fitclub.module.card.service.CardService;
import com.fitclub.module.checkin.controller.CheckinController;
import com.fitclub.module.checkin.dto.CheckinDTO;
import com.fitclub.module.checkin.entity.CheckinRecord;
import com.fitclub.module.checkin.service.CheckinService;
import com.fitclub.module.checkin.vo.CheckinVO;
import com.fitclub.module.finance.controller.FinanceController;
import com.fitclub.module.finance.entity.FinanceExpense;
import com.fitclub.module.finance.service.FinanceService;
import com.fitclub.module.member.controller.MemberController;
import com.fitclub.module.member.dto.MemberDTO;
import com.fitclub.module.member.service.MemberService;
import com.fitclub.module.member.vo.MemberVO;
import com.fitclub.module.resource.controller.ResourceController;
import com.fitclub.module.resource.entity.Venue;
import com.fitclub.module.resource.service.ResourceService;
import com.fitclub.module.stats.controller.StatsController;
import com.fitclub.module.stats.service.StatsService;
import com.fitclub.module.stats.vo.CoachWorkbenchVO;
import com.fitclub.module.stats.vo.DashboardVO;
import com.fitclub.security.DataScopeContext;
import com.fitclub.security.LoginUser;
import com.fitclub.security.UserContext;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ControllerDelegationTest {
    @Mock BookingService bookingService;
    @Mock CheckinService checkinService;
    @Mock CardService cardService;
    @Mock StatsService statsService;
    @Mock FinanceService financeService;
    @Mock OperationLogService operationLogService;
    @Mock MemberService memberService;
    @Mock ResourceService resourceService;

    @BeforeEach
    void setUp() {
        UserContext.set(new LoginUser(1L, "member001", List.of("MEMBER")));
        DataScopeContext.set(new DataScopeContext.Scope(1L, 3L, 7L, false));
    }

    @AfterEach
    void tearDown() {
        DataScopeContext.clear();
        UserContext.clear();
    }

    @Test
    void bookingControllerDelegatesAll() {
        BookingController c = new BookingController(bookingService);
        BookingCreateDTOBuilder b = new BookingCreateDTOBuilder();
        when(bookingService.createBooking(eq(3L), any())).thenReturn(new Booking());
        assertEquals("OK", c.create(b.dto()).getCode());
        when(bookingService.pageByMember(eq(3L), any(), eq(1L), eq(20L))).thenReturn(new Page<>(1, 20));
        assertEquals("OK", c.myBookings("BOOKED", 1, 20).getCode());
        assertEquals("OK", c.cancel("BK001", "原因").getCode());
        when(bookingService.pageByCoach(eq(7L), any(), eq(1L), eq(20L))).thenReturn(new Page<>(1, 20));
        assertEquals("OK", c.coachBookings(LocalDate.now(), 1, 20).getCode());
        when(bookingService.occupiedCoachSlots(1L, LocalDate.now())).thenReturn(List.of());
        assertEquals("OK", c.occupiedSlots(1L, LocalDate.now()).getCode());
    }

    @Test
    void bookingControllerRejectsMissingScope() {
        DataScopeContext.clear();
        BookingController c = new BookingController(bookingService);
        assertThrows(BusinessException.class, () -> c.myBookings(null, 1, 20));
    }

    @Test
    void checkinControllerDelegatesAll() {
        CheckinController c = new CheckinController(checkinService);
        CheckinDTO dto = new CheckinDTO();
        dto.setBookingNo("BK001");
        when(checkinService.checkin(eq(3L), any())).thenReturn(CheckinVO.builder().calories(200).build());
        assertEquals(200, c.checkin(dto).getData().getCalories());
        when(checkinService.pageMine(eq(3L), any(), any(), eq(1L), eq(20L))).thenReturn(new Page<>(1, 20));
        assertEquals("OK", c.myRecords(null, null, 1, 20).getCode());
        when(checkinService.summary(eq(3L), any(), any())).thenReturn(Map.of("count", 2));
        assertEquals(2, c.mySummary(null, null).getData().get("count"));

        DataScopeContext.clear();
        assertThrows(BusinessException.class, () -> c.myRecords(null, null, 1, 20));
    }

    @Test
    void cardControllerDelegatesAll() {
        CardController c = new CardController(cardService);
        when(cardService.types(1, 20)).thenReturn(new Page<>(1, 20));
        when(cardService.saveType(any())).thenReturn(new com.fitclub.module.card.entity.MemberCardType());
        assertEquals("OK", c.types(1, 20).getCode());
        assertEquals("OK", c.saveType(new com.fitclub.module.card.entity.MemberCardType()).getCode());
        when(cardService.page(3L, 1, 20)).thenReturn(new Page<>(1, 20));
        assertEquals("OK", c.adminCards(3L, 1, 20).getCode());
        assertEquals("OK", c.freeze(1L).getCode());
        assertEquals("OK", c.unfreeze(1L).getCode());
        assertEquals("OK", c.myCards(1, 20).getCode());
        DataScopeContext.clear();
        assertThrows(BusinessException.class, () -> c.myCards(1, 20));
    }

    @Test
    void statsControllerDelegatesAll() {
        StatsController c = new StatsController(statsService, checkinService);
        when(statsService.adminDashboard(any())).thenReturn(DashboardVO.builder().month("2026-12").build());
        assertEquals("2026-12", c.adminDashboard(null).getData().getMonth());
        when(statsService.coachWorkbench(7L)).thenReturn(CoachWorkbenchVO.builder().studentCount(5).build());
        assertEquals(5, c.coachWorkbench().getData().getStudentCount());
        when(statsService.studentBookings(eq(7L), any(), any())).thenReturn(List.of());
        assertEquals("OK", c.studentBookings(null, null).getCode());
        when(checkinService.pageByMemberForCoach(eq(99L), any(), any(), eq(1L), eq(100L))).thenReturn(new Page<>(1, 100));
        assertEquals("OK", c.studentTraining(99L, null, null).getCode());
        DataScopeContext.clear();
        assertThrows(BusinessException.class, () -> c.coachWorkbench());
    }

    @Test
    void financeAndAuditAndProfileControllers() {
        FinanceController fc = new FinanceController(financeService);
        when(financeService.page(any(), any(), eq(1L), eq(20L))).thenReturn(new Page<>(1, 20));
        when(financeService.create(any(), any())).thenReturn(new FinanceExpense());
        assertEquals("OK", fc.page(null, null, 1, 20).getCode());
        assertEquals("OK", fc.create(new FinanceExpense()).getCode());

        OperationLogController lc = new OperationLogController(operationLogService);
        when(operationLogService.page(any(), any(), any(), any(), eq(1L), eq(20L))).thenReturn(new Page<>(1, 20));
        assertEquals("OK", lc.page(null, null, null, null, 1, 20).getCode());

        ProfileController pc = new ProfileController();
        assertEquals(3L, pc.memberProfile().getData().get("memberId"));
        assertEquals(7L, pc.coachProfile().getData().get("coachId"));
        DataScopeContext.clear();
        assertThrows(BusinessException.class, () -> pc.memberProfile());
        assertThrows(BusinessException.class, () -> pc.coachProfile());
    }

    @Test
    void memberAndResourceControllersDelegate() {
        MemberController mc = new MemberController(memberService);
        when(memberService.page(any(), any(), any(), eq(1L), eq(10L))).thenReturn(new PageResult<>());
        when(memberService.getById(1L)).thenReturn(new MemberVO(1L, "M1", "张三", "M", "138****0001", 1L, "王强", LocalDate.now(), "ACTIVE"));
        MemberVO vo = new MemberVO(1L, "M1", "张三", "M", "138****0001", 1L, "王强", LocalDate.now(), "ACTIVE");
        when(memberService.create(any())).thenReturn(vo);
        when(memberService.update(any())).thenReturn(vo);
        assertEquals("OK", mc.page(null, null, null, 1, 10).getCode());
        assertEquals("OK", mc.get(1L).getCode());
        assertEquals("OK", mc.create(new MemberDTO()).getCode());
        assertEquals("OK", mc.update(new MemberDTO()).getCode());
        assertEquals("OK", mc.disable(1L).getCode());

        ResourceController rc = new ResourceController(resourceService);
        IPage<Venue> vp = new Page<>(1, 20);
        when(resourceService.venues(1, 20)).thenReturn(vp);
        when(resourceService.saveVenue(any())).thenReturn(new Venue());
        when(resourceService.items(1, 20)).thenReturn(new Page<>(1, 20));
        when(resourceService.saveItem(any())).thenReturn(new com.fitclub.module.resource.entity.FitnessItem());
        when(resourceService.equipments(1, 20)).thenReturn(new Page<>(1, 20));
        when(resourceService.saveEquipment(any())).thenReturn(new com.fitclub.module.resource.entity.Equipment());
        assertEquals("OK", rc.venues(1, 20).getCode());
        assertEquals("OK", rc.saveVenue(new Venue()).getCode());
        assertEquals("OK", rc.deleteVenue(1L).getCode());
        assertEquals("OK", rc.items(1, 20).getCode());
        assertEquals("OK", rc.saveItem(new com.fitclub.module.resource.entity.FitnessItem()).getCode());
        assertEquals("OK", rc.deleteItem(1L).getCode());
        assertEquals("OK", rc.equipments(1, 20).getCode());
        assertEquals("OK", rc.saveEquipment(new com.fitclub.module.resource.entity.Equipment()).getCode());
        assertEquals("OK", rc.deleteEquipment(1L).getCode());
    }

    private static class BookingCreateDTOBuilder {
        com.fitclub.module.booking.dto.BookingCreateDTO dto() {
            return new com.fitclub.module.booking.dto.BookingCreateDTO();
        }
    }
}

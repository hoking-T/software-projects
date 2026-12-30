package com.fitclub.common;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.validation.ConstraintViolationException;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class CommonComponentsTest {
    @Test
    void resultOkAndFail() {
        Result<String> ok = Result.ok("data");
        assertEquals("OK", ok.getCode());
        assertEquals("data", ok.getData());
        Result<Void> fail = Result.fail(ErrorCode.BOOKING_CONFLICT);
        assertEquals("BOOKING_CONFLICT", fail.getCode());
        assertEquals(ErrorCode.BOOKING_CONFLICT.getMessage(), fail.getMessage());
        assertEquals("OK", Result.ok().getCode());
    }

    @Test
    void pageResultConvert() {
        Page<String> p = new Page<>(1, 10);
        p.setRecords(List.of("a", "bb", "ccc"));
        p.setTotal(3);
        PageResult<Integer> converted = PageResult.of(p, String::length);
        assertEquals(3, converted.getTotal());
        assertEquals(List.of(1, 2, 3), converted.getRecords());
    }

    @Test
    void businessExceptionCarriesErrorCode() {
        BusinessException e = new BusinessException(ErrorCode.CARD_INVALID, "自定义提示");
        assertEquals(ErrorCode.CARD_INVALID, e.getErrorCode());
        assertEquals("自定义提示", e.getMessage());
    }

    @Test
    void globalExceptionHandlerMapsAllTypes() {
        GlobalExceptionHandler handler = new GlobalExceptionHandler();
        assertEquals(HttpStatus.CONFLICT,
                handler.handleBusiness(new BusinessException(ErrorCode.BOOKING_CONFLICT)).getStatusCode());
        var binding = new BeanPropertyBindingResult(new Object(), "dto");
        binding.addError(new FieldError("dto", "name", "姓名不能为空"));
        var valid = handler.handleValid(new MethodArgumentNotValidException(
                org.springframework.core.MethodParameter.forMethodOrConstructor(
                        CommonComponentsTest.class.getDeclaredMethods()[0], 0), binding));
        assertEquals(HttpStatus.BAD_REQUEST, valid.getStatusCode());
        assertTrue(valid.getBody().getMessage().contains("姓名不能为空"));
        assertEquals(HttpStatus.BAD_REQUEST, handler.handleConstraint(new ConstraintViolationException("x", Set.of())).getStatusCode());
        assertEquals(HttpStatus.CONFLICT, handler.handleDuplicate(new DuplicateKeyException("dup")).getStatusCode());
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, handler.handleOther(new RuntimeException("boom")).getStatusCode());
    }
}

package com.fitclub.common;

import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.function.Function;

/** 统一分页响应 PageResult&lt;T&gt;：{records, total, page, size} */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PageResult<T> {
    private List<T> records;
    private long total;
    private long page;
    private long size;

    public static <E, T> PageResult<T> of(IPage<E> page, Function<E, T> converter) {
        return new PageResult<>(
            page.getRecords().stream().map(converter).toList(),
            page.getTotal(),
            page.getCurrent(),
            page.getSize()
        );
    }
}

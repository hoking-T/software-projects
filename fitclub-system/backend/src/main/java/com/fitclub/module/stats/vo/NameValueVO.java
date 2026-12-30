package com.fitclub.module.stats.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** 图表通用二元组：名称 + 数值 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class NameValueVO {
    private String name;
    private Long value;
}

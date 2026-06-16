package com.xxl.operate.log.beans;

import lombok.Data;

/**
 * 操作人信息类
 *
 * @author xxl
 * @date 2026/1/14 09:30
 */
@Data
public class Operator {

    /**
     * 操作人ID
     */
    private String operatorId;

    /**
     * 操作人名称
     */
    private String operatorName;
}

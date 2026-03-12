package com.bamboohub.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class LifecycleStatusDTO {
    /**
     * 状态: completed(已完成)/in_use(使用中)/partial_returned(部分归还)/returned(已归还)/scrapped(已报废)
     */
    private String status;
    
    /**
     * 已消耗数量
     */
    private BigDecimal consumedQuantity;
    
    /**
     * 已归还数量
     */
    private BigDecimal returnedQuantity;
    
    /**
     * 已报废数量
     */
    private BigDecimal scrappedQuantity;
}

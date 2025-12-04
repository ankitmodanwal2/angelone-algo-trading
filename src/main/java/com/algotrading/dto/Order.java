package com.algotrading.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Order {
    private String orderId;
    private String uniqueOrderId;
    private String tradingSymbol;
    private String exchange;
    private String transactionType;
    private String orderType;
    private String productType;
    private Integer quantity;
    private Integer filledQuantity;
    private Double price;
    private Double averagePrice;
    private String status;
    private String orderTimestamp;
    private String updateTime;
}

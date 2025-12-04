package com.algotrading.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderResponse {
    private boolean success;
    private String message;
    private String orderId;
    private String uniqueOrderId;
}
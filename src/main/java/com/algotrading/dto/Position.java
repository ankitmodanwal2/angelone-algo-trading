package com.algotrading.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Position {
    private String tradingSymbol;
    private String symbolToken;
    private String exchange;
    private String productType;
    private Integer netQuantity;
    private Double averagePrice;
    private Double ltp;
    private Double pnl;
    private Double pnlPercentage;
    private Double buyQuantity;
    private Double sellQuantity;
    private Double buyPrice;
    private Double sellPrice;
}
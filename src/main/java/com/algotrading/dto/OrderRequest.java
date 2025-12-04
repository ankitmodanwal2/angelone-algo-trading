package com.algotrading.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderRequest {
    private String variety;           // NORMAL, STOPLOSS, AMO
    private String tradingSymbol;     // e.g., RELIANCE-EQ
    private String symbolToken;       // Symbol token from AngelOne
    private String transactionType;   // BUY or SELL
    private String exchange;          // NSE, BSE, NFO, etc.
    private String orderType;         // MARKET, LIMIT, STOPLOSS_LIMIT
    private String productType;       // DELIVERY, INTRADAY, MARGIN
    private String duration;          // DAY, IOC
    private Double price;
    private Double squareOff;
    private Double stopLoss;
    private Integer quantity;
}

package com.algotrading.service;

import com.algotrading.config.AngelOneConfig;
import com.algotrading.dto.*;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import okhttp3.*;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class AngelOneService {

    private final AngelOneConfig config;
    private final OkHttpClient httpClient;
    private final ObjectMapper objectMapper;
    private String jwtToken;
    private String feedToken;
    private String refreshToken;

    public AngelOneService(AngelOneConfig config) {
        this.config = config;
        this.httpClient = new OkHttpClient();
        this.objectMapper = new ObjectMapper();
    }

    public LoginResponse login(LoginRequest loginRequest) {
        try {
            Map<String, String> requestBody = new HashMap<>();
            requestBody.put("clientcode", loginRequest.getClientId());
            requestBody.put("password", loginRequest.getPassword());
            if (loginRequest.getTotp() != null && !loginRequest.getTotp().isEmpty()) {
                requestBody.put("totp", loginRequest.getTotp());
            }

            String json = objectMapper.writeValueAsString(requestBody);

            RequestBody body = RequestBody.create(
                    json, MediaType.parse("application/json")
            );

            Request request = new Request.Builder()
                    .url(config.getApiUrl() + "/rest/auth/angelbroking/user/v1/loginByPassword")
                    .post(body)
                    .addHeader("Content-Type", "application/json")
                    .addHeader("Accept", "application/json")
                    .addHeader("X-UserType", "USER")
                    .addHeader("X-SourceID", "WEB")
                    .addHeader("X-ClientLocalIP", "CLIENT_LOCAL_IP")
                    .addHeader("X-ClientPublicIP", "CLIENT_PUBLIC_IP")
                    .addHeader("X-MACAddress", "MAC_ADDRESS")
                    .addHeader("X-PrivateKey", config.getApiKey())
                    .build();

            Response response = httpClient.newCall(request).execute();
            String responseBody = response.body().string();

            log.debug("Login response: {}", responseBody);

            if (response.isSuccessful()) {
                JsonNode jsonNode = objectMapper.readTree(responseBody);
                JsonNode data = jsonNode.get("data");

                this.jwtToken = data.get("jwtToken").asText();
                this.refreshToken = data.get("refreshToken").asText();
                this.feedToken = data.get("feedToken").asText();

                return new LoginResponse(true, "Login successful",
                        jwtToken, refreshToken, feedToken);
            } else {
                return new LoginResponse(false, "Login failed: " + responseBody,
                        null, null, null);
            }

        } catch (Exception e) {
            log.error("Login error", e);
            return new LoginResponse(false, "Login error: " + e.getMessage(),
                    null, null, null);
        }
    }

    public List<Position> getPositions() {
        try {
            Request request = new Request.Builder()
                    .url(config.getApiUrl() + "/rest/secure/angelbroking/order/v1/getPosition")
                    .get()
                    .addHeader("Authorization", "Bearer " + jwtToken)
                    .addHeader("Content-Type", "application/json")
                    .addHeader("Accept", "application/json")
                    .addHeader("X-UserType", "USER")
                    .addHeader("X-SourceID", "WEB")
                    .addHeader("X-ClientLocalIP", "CLIENT_LOCAL_IP")
                    .addHeader("X-ClientPublicIP", "CLIENT_PUBLIC_IP")
                    .addHeader("X-MACAddress", "MAC_ADDRESS")
                    .addHeader("X-PrivateKey", config.getApiKey())
                    .build();

            Response response = httpClient.newCall(request).execute();
            String responseBody = response.body().string();

            log.debug("Positions response: {}", responseBody);

            if (response.isSuccessful()) {
                JsonNode jsonNode = objectMapper.readTree(responseBody);
                JsonNode data = jsonNode.get("data");

                List<Position> positions = new ArrayList<>();
                if (data != null && data.isArray()) {
                    for (JsonNode posNode : data) {
                        Position position = parsePosition(posNode);
                        positions.add(position);
                    }
                }

                return positions;
            } else {
                log.error("Failed to fetch positions: {}", responseBody);
                return new ArrayList<>();
            }

        } catch (Exception e) {
            log.error("Error fetching positions", e);
            return new ArrayList<>();
        }
    }

    public List<Order> getOrders() {
        try {
            Request request = new Request.Builder()
                    .url(config.getApiUrl() + "/rest/secure/angelbroking/order/v1/getOrderBook")
                    .get()
                    .addHeader("Authorization", "Bearer " + jwtToken)
                    .addHeader("Content-Type", "application/json")
                    .addHeader("Accept", "application/json")
                    .addHeader("X-UserType", "USER")
                    .addHeader("X-SourceID", "WEB")
                    .addHeader("X-ClientLocalIP", "CLIENT_LOCAL_IP")
                    .addHeader("X-ClientPublicIP", "CLIENT_PUBLIC_IP")
                    .addHeader("X-MACAddress", "MAC_ADDRESS")
                    .addHeader("X-PrivateKey", config.getApiKey())
                    .build();

            Response response = httpClient.newCall(request).execute();
            String responseBody = response.body().string();

            log.debug("Orders response: {}", responseBody);

            if (response.isSuccessful()) {
                JsonNode jsonNode = objectMapper.readTree(responseBody);
                JsonNode data = jsonNode.get("data");

                List<Order> orders = new ArrayList<>();
                if (data != null && data.isArray()) {
                    for (JsonNode orderNode : data) {
                        Order order = parseOrder(orderNode);
                        orders.add(order);
                    }
                }

                return orders;
            } else {
                log.error("Failed to fetch orders: {}", responseBody);
                return new ArrayList<>();
            }

        } catch (Exception e) {
            log.error("Error fetching orders", e);
            return new ArrayList<>();
        }
    }

    public OrderResponse placeOrder(OrderRequest orderRequest) {
        try {
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("variety", orderRequest.getVariety() != null ?
                    orderRequest.getVariety() : "NORMAL");
            requestBody.put("tradingsymbol", orderRequest.getTradingSymbol());
            requestBody.put("symboltoken", orderRequest.getSymbolToken());
            requestBody.put("transactiontype", orderRequest.getTransactionType());
            requestBody.put("exchange", orderRequest.getExchange());
            requestBody.put("ordertype", orderRequest.getOrderType());
            requestBody.put("producttype", orderRequest.getProductType());
            requestBody.put("duration", orderRequest.getDuration() != null ?
                    orderRequest.getDuration() : "DAY");
            requestBody.put("price", orderRequest.getPrice() != null ?
                    orderRequest.getPrice().toString() : "0");
            requestBody.put("squareoff", orderRequest.getSquareOff() != null ?
                    orderRequest.getSquareOff().toString() : "0");
            requestBody.put("stoploss", orderRequest.getStopLoss() != null ?
                    orderRequest.getStopLoss().toString() : "0");
            requestBody.put("quantity", orderRequest.getQuantity().toString());

            String json = objectMapper.writeValueAsString(requestBody);

            RequestBody body = RequestBody.create(
                    json, MediaType.parse("application/json")
            );

            Request request = new Request.Builder()
                    .url(config.getApiUrl() + "/rest/secure/angelbroking/order/v1/placeOrder")
                    .post(body)
                    .addHeader("Authorization", "Bearer " + jwtToken)
                    .addHeader("Content-Type", "application/json")
                    .addHeader("Accept", "application/json")
                    .addHeader("X-UserType", "USER")
                    .addHeader("X-SourceID", "WEB")
                    .addHeader("X-ClientLocalIP", "CLIENT_LOCAL_IP")
                    .addHeader("X-ClientPublicIP", "CLIENT_PUBLIC_IP")
                    .addHeader("X-MACAddress", "MAC_ADDRESS")
                    .addHeader("X-PrivateKey", config.getApiKey())
                    .build();

            Response response = httpClient.newCall(request).execute();
            String responseBody = response.body().string();

            log.debug("Place order response: {}", responseBody);

            if (response.isSuccessful()) {
                JsonNode jsonNode = objectMapper.readTree(responseBody);
                JsonNode data = jsonNode.get("data");

                String orderId = data.get("orderid").asText();
                String uniqueOrderId = data.has("uniqueorderid") ?
                        data.get("uniqueorderid").asText() : orderId;

                return new OrderResponse(true, "Order placed successfully",
                        orderId, uniqueOrderId);
            } else {
                return new OrderResponse(false, "Failed to place order: " + responseBody,
                        null, null);
            }

        } catch (Exception e) {
            log.error("Error placing order", e);
            return new OrderResponse(false, "Error: " + e.getMessage(), null, null);
        }
    }

    public OrderResponse cancelOrder(String orderId, String variety) {
        try {
            Map<String, String> requestBody = new HashMap<>();
            requestBody.put("variety", variety != null ? variety : "NORMAL");
            requestBody.put("orderid", orderId);

            String json = objectMapper.writeValueAsString(requestBody);

            RequestBody body = RequestBody.create(
                    json, MediaType.parse("application/json")
            );

            Request request = new Request.Builder()
                    .url(config.getApiUrl() + "/rest/secure/angelbroking/order/v1/cancelOrder")
                    .post(body)
                    .addHeader("Authorization", "Bearer " + jwtToken)
                    .addHeader("Content-Type", "application/json")
                    .addHeader("Accept", "application/json")
                    .addHeader("X-UserType", "USER")
                    .addHeader("X-SourceID", "WEB")
                    .addHeader("X-ClientLocalIP", "CLIENT_LOCAL_IP")
                    .addHeader("X-ClientPublicIP", "CLIENT_PUBLIC_IP")
                    .addHeader("X-MACAddress", "MAC_ADDRESS")
                    .addHeader("X-PrivateKey", config.getApiKey())
                    .build();

            Response response = httpClient.newCall(request).execute();
            String responseBody = response.body().string();

            log.debug("Cancel order response: {}", responseBody);

            if (response.isSuccessful()) {
                return new OrderResponse(true, "Order cancelled successfully",
                        orderId, null);
            } else {
                return new OrderResponse(false, "Failed to cancel order: " + responseBody,
                        null, null);
            }

        } catch (Exception e) {
            log.error("Error cancelling order", e);
            return new OrderResponse(false, "Error: " + e.getMessage(), null, null);
        }
    }

    private Position parsePosition(JsonNode node) {
        Position position = new Position();
        position.setTradingSymbol(node.get("tradingsymbol").asText());
        position.setSymbolToken(node.get("symboltoken").asText());
        position.setExchange(node.get("exchange").asText());
        position.setProductType(node.get("producttype").asText());
        position.setNetQuantity(node.get("netqty").asInt());
        position.setAveragePrice(node.get("totalbuyavgprice").asDouble());
        position.setLtp(node.get("ltp").asDouble());
        position.setPnl(node.get("pnl").asDouble());

        double avgPrice = position.getAveragePrice();
        if (avgPrice > 0) {
            position.setPnlPercentage((position.getPnl() /
                    (avgPrice * position.getNetQuantity())) * 100);
        }

        return position;
    }

    private Order parseOrder(JsonNode node) {
        Order order = new Order();
        order.setOrderId(node.get("orderid").asText());
        order.setUniqueOrderId(node.has("uniqueorderid") ?
                node.get("uniqueorderid").asText() : null);
        order.setTradingSymbol(node.get("tradingsymbol").asText());
        order.setExchange(node.get("exchange").asText());
        order.setTransactionType(node.get("transactiontype").asText());
        order.setOrderType(node.get("ordertype").asText());
        order.setProductType(node.get("producttype").asText());
        order.setQuantity(node.get("quantity").asInt());
        order.setFilledQuantity(node.get("filledshares").asInt());
        order.setPrice(node.get("price").asDouble());
        order.setAveragePrice(node.get("averageprice").asDouble());
        order.setStatus(node.get("status").asText());
        order.setOrderTimestamp(node.get("ordertime").asText());
        order.setUpdateTime(node.get("updatetime").asText());

        return order;
    }

    public String getJwtToken() {
        return jwtToken;
    }

    public String getFeedToken() {
        return feedToken;
    }
}
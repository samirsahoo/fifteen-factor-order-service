package com.samirsahoo.fifteenfactor.orders.service;

import com.samirsahoo.fifteenfactor.orders.domain.Order;

import java.util.List;

public interface OrderService {

    Order createOrder(String sku, int quantity, String currency);

    Order getOrder(String orderId);

    List<Order> listOrders();

    Order cancelOrder(String orderId);
}

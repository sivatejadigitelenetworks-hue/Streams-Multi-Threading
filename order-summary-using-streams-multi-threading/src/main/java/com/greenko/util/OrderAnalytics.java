package com.greenko.util;

import java.util.*;
import java.util.stream.Collectors;

import com.greenko.model.Order;
import com.greenko.model.OrderStatus;

public class OrderAnalytics {
	
	// Method 1: Total revenue for DELIVERED orders only
    public double getTotalRevenueForDeliveredOrders(List<Order> orders) {
        return orders.stream()
                     .filter(order -> order.getStatus() == OrderStatus.DELIVERED)
                     .mapToDouble(Order::getAmount)
                     .sum();
    }
 
    // Method 2: Revenue per city
    public Map<String, Double> getRevenuePerCity(List<Order> orders) {
        return orders.stream()
                     .filter(order -> order.getStatus() == OrderStatus.DELIVERED)  // Filter for DELIVERED orders
                     .collect(Collectors.groupingBy(Order::getCity, Collectors.summingDouble(Order::getAmount)));
    }
 
    // Method 3: Top 3 categories by revenue
    public Map<String, Double> getTopCategoriesByRevenue(List<Order> orders) {
        return orders.stream()
                     .filter(order -> order.getStatus() == OrderStatus.DELIVERED)  // Filter for DELIVERED orders
                     .collect(Collectors.groupingBy(Order::getCategory, Collectors.summingDouble(Order::getAmount)))
                     .entrySet()
                     .stream()
                     .sorted((entry1, entry2) -> Double.compare(entry2.getValue(), entry1.getValue()))  // Sort by revenue in descending order
                     .limit(3)  // Take top 3
                     .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (e1, e2) -> e1, LinkedHashMap::new));
    }

}

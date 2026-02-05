package com.greenko.util;

import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Collectors;

import com.greenko.model.Order;
import com.greenko.model.OrderStatus;

public class OrderAnalyticsParallel {
	
	private static final ExecutorService executorService = Executors.newFixedThreadPool(3);
	 
    // Method 1: Total revenue for DELIVERED orders only (parallelized)
    public Future<Double> getTotalRevenueForDeliveredOrdersAsync(List<Order> orders) {
        return executorService.submit(() -> 
            orders.stream()
                  .filter(order -> order.getStatus() == OrderStatus.DELIVERED)
                  .mapToDouble(Order::getAmount)
                  .sum()
        );
    }
 
    // Method 2: Revenue per city (parallelized)
    public Future<Map<String, Double>> getRevenuePerCityAsync(List<Order> orders) {
        return executorService.submit(() -> 
            orders.stream()
                  .filter(order -> order.getStatus() == OrderStatus.DELIVERED)
                  .collect(Collectors.groupingBy(Order::getCity, Collectors.summingDouble(Order::getAmount)))
        );
    }
 
    // Method 3: Top 3 categories by revenue (parallelized)
    public Future<Map<String, Double>> getTopCategoriesByRevenueAsync(List<Order> orders) {
        return executorService.submit(() -> 
            orders.stream()
                  .filter(order -> order.getStatus() == OrderStatus.DELIVERED)
                  .collect(Collectors.groupingBy(Order::getCategory, Collectors.summingDouble(Order::getAmount)))
                  .entrySet()
                  .stream()
                  .sorted((entry1, entry2) -> Double.compare(entry2.getValue(), entry1.getValue()))
                  .limit(3)
                  .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (e1, e2) -> e1, LinkedHashMap::new))
        );
    }
 
    public static void main(String[] args) throws InterruptedException, ExecutionException {
        // Sample data (replace with real data)
        List<Order> orders = Arrays.asList(
            new Order("O1", "C1", "ELECTRONICS", 1500, "Hyderabad", OrderStatus.DELIVERED),
            new Order("O2", "C2", "BOOKS", 200, "Bangalore", OrderStatus.CANCELLED),
            new Order("O3", "C3", "ELECTRONICS", 3000, "Hyderabad", OrderStatus.DELIVERED)
        );
 
        OrderAnalyticsParallel analytics = new OrderAnalyticsParallel();
 
        // Get results in parallel
        Future<Double> totalRevenueFuture = analytics.getTotalRevenueForDeliveredOrdersAsync(orders);
        Future<Map<String, Double>> revenuePerCityFuture = analytics.getRevenuePerCityAsync(orders);
        Future<Map<String, Double>> topCategoriesFuture = analytics.getTopCategoriesByRevenueAsync(orders);
 
        // Wait for results
        double totalRevenue = totalRevenueFuture.get();
        Map<String, Double> revenuePerCity = revenuePerCityFuture.get();
        Map<String, Double> topCategories = topCategoriesFuture.get();
 
        // Print results
        System.out.println("Total Revenue for Delivered Orders: " + totalRevenue);
        System.out.println("Revenue Per City: " + revenuePerCity);
        System.out.println("Top Categories by Revenue: " + topCategories);
        // Shutdown the executor service
        executorService.shutdown();
    }

}

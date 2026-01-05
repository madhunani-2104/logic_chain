package com.logichain.service;

import com.logichain.entity.*;
import com.logichain.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AnalyticsService {
    private final OrderRepository orderRepository;
    private final InventoryRepository inventoryRepository;
    private final ShipmentRepository shipmentRepository;
    private final SupplierRepository supplierRepository;
    private final CustomerRepository customerRepository;

    public Map<String, Object> getDashboardMetrics() {
        Map<String, Object> metrics = new HashMap<>();

        LocalDateTime today = LocalDateTime.now();
        LocalDateTime weekAgo = today.minusDays(7);
        LocalDateTime monthAgo = today.minusDays(30);

        // Sales metrics
        Double weeklyRevenue = orderRepository.getRevenueBetweenDates(weekAgo, today);
        Double monthlyRevenue = orderRepository.getRevenueBetweenDates(monthAgo, today);

        // Order metrics
        long pendingOrders = orderRepository.countByStatus(Order.OrderStatus.PENDING);
        long processingOrders = orderRepository.countByStatus(Order.OrderStatus.PROCESSING);
        long shippedOrders = orderRepository.countByStatus(Order.OrderStatus.SHIPPED);

        // Inventory metrics
        List<Inventory> lowStockItems = inventoryRepository.findLowStockItems();
        List<Inventory> criticalItems = inventoryRepository.findCriticalStockItems();

        // Shipment metrics
        List<Shipment> delayedShipments = shipmentRepository.findDelayedShipments();
        List<Shipment> activeShipments = shipmentRepository.findActiveShipments();

        // Customer metrics
        long totalCustomers = customerRepository.count();

        metrics.put("weeklyRevenue", weeklyRevenue != null ? weeklyRevenue : 0);
        metrics.put("monthlyRevenue", monthlyRevenue != null ? monthlyRevenue : 0);
        metrics.put("pendingOrders", pendingOrders);
        metrics.put("processingOrders", processingOrders);
        metrics.put("shippedOrders", shippedOrders);
        metrics.put("lowStockItems", lowStockItems.size());
        metrics.put("criticalItems", criticalItems.size());
        metrics.put("delayedShipments", delayedShipments.size());
        metrics.put("activeShipments", activeShipments.size());
        metrics.put("totalCustomers", totalCustomers);

        return metrics;
    }

    public Map<String, Object> getMonthlySalesTrend(int months) {
        Map<String, Object> trend = new HashMap<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMM yyyy");

        List<String> labels = new ArrayList<>();
        List<Double> revenueData = new ArrayList<>();
        List<Long> orderCountData = new ArrayList<>();

        for (int i = months - 1; i >= 0; i--) {
            LocalDateTime monthStart = LocalDateTime.now().minusMonths(i)
                    .withDayOfMonth(1)
                    .withHour(0).withMinute(0).withSecond(0);

            LocalDateTime monthEnd = monthStart.plusMonths(1).minusSeconds(1);

            String monthLabel = monthStart.format(formatter);
            Double monthlyRevenue = orderRepository.getRevenueBetweenDates(monthStart, monthEnd);

            List<Order> monthlyOrders = orderRepository.findOrdersInPeriod(monthStart, monthEnd);

            labels.add(monthLabel);
            revenueData.add(monthlyRevenue != null ? monthlyRevenue : 0);
            orderCountData.add((long) monthlyOrders.size());
        }

        trend.put("labels", labels);
        trend.put("revenue", revenueData);
        trend.put("orderCount", orderCountData);

        return trend;
    }

    public Map<String, Object> getInventoryAnalytics() {
        Map<String, Object> analytics = new HashMap<>();

        List<Object[]> categorySummary = inventoryRepository.getInventorySummaryByCategory();
        List<Object[]> warehouseSummary = inventoryRepository.getInventorySummaryByWarehouse();

        List<Map<String, Object>> categoryData = categorySummary.stream()
                .map(arr -> Map.of(
                        "category", arr[0],
                        "quantity", arr[1],
                        "value", arr[2]
                ))
                .collect(Collectors.toList());

        List<Map<String, Object>> warehouseData = warehouseSummary.stream()
                .map(arr -> Map.of(
                        "warehouse", ((Warehouse) arr[0]).getName(),
                        "quantity", arr[1],
                        "value", arr[2]
                ))
                .collect(Collectors.toList());

        List<Inventory> lowStock = inventoryRepository.findLowStockItems();
        List<Inventory> critical = inventoryRepository.findCriticalStockItems();

        double totalInventoryValue = categoryData.stream()
                .mapToDouble(item -> (Double) item.get("value"))
                .sum();

        analytics.put("categoryDistribution", categoryData);
        analytics.put("warehouseDistribution", warehouseData);
        analytics.put("lowStockItems", lowStock.size());
        analytics.put("criticalItems", critical.size());
        analytics.put("totalInventoryValue", totalInventoryValue);
        analytics.put("turnoverRate", calculateInventoryTurnover());

        return analytics;
    }

    public Map<String, Object> getSupplyChainPerformance() {
        Map<String, Object> performance = new HashMap<>();

        // Supplier performance
        List<Supplier> suppliers = supplierRepository.findAll();
        double avgOnTimeDelivery = suppliers.stream()
                .filter(s -> s.getOnTimeDeliveryRate() != null)
                .mapToDouble(Supplier::getOnTimeDeliveryRate)
                .average()
                .orElse(0);

        // Shipment performance
        List<Shipment> shipments = shipmentRepository.findAll();
        long totalShipments = shipments.size();
        long deliveredOnTime = shipments.stream()
                .filter(s -> s.getStatus() == Shipment.ShipmentStatus.DELIVERED)
                .filter(s -> s.getActualDeliveryDate() != null &&
                        s.getEstimatedDeliveryDate() != null &&
                        !s.getActualDeliveryDate().isAfter(s.getEstimatedDeliveryDate()))
                .count();

        double onTimeDeliveryRate = totalShipments > 0 ?
                (double) deliveredOnTime / totalShipments * 100 : 0;

        // Order fulfillment rate
        List<Order> orders = orderRepository.findAll();
        long totalOrders = orders.size();
        long fulfilledOrders = orders.stream()
                .filter(o -> o.getStatus() == Order.OrderStatus.DELIVERED)
                .count();

        double orderFulfillmentRate = totalOrders > 0 ?
                (double) fulfilledOrders / totalOrders * 100 : 0;

        performance.put("supplierOnTimeDelivery", avgOnTimeDelivery);
        performance.put("shipmentOnTimeDelivery", onTimeDeliveryRate);
        performance.put("orderFulfillmentRate", orderFulfillmentRate);
        performance.put("avgOrderProcessingTime", calculateAvgProcessingTime());
        performance.put("inventoryAccuracy", calculateInventoryAccuracy());

        return performance;
    }

    public Map<String, Object> getForecastingData() {
        Map<String, Object> forecast = new HashMap<>();

        // Simple forecasting based on historical data
        LocalDateTime sixMonthsAgo = LocalDateTime.now().minusMonths(6);
        LocalDateTime now = LocalDateTime.now();

        List<Order> pastOrders = orderRepository.findOrdersInPeriod(sixMonthsAgo, now);
        List<Object[]> monthlySales = new ArrayList<>();

        // Group by month
        Map<String, Double> monthlyRevenue = new LinkedHashMap<>();
        DateTimeFormatter monthFormatter = DateTimeFormatter.ofPattern("yyyy-MM");

        for (Order order : pastOrders) {
            String month = order.getOrderDate().format(monthFormatter);
            double revenue = order.getTotalAmount().doubleValue();
            monthlyRevenue.put(month, monthlyRevenue.getOrDefault(month, 0.0) + revenue);
        }

        // Calculate forecast for next 3 months (simple moving average)
        List<Double> revenueValues = new ArrayList<>(monthlyRevenue.values());
        if (revenueValues.size() >= 3) {
            double lastThreeMonthAvg = revenueValues.subList(
                            revenueValues.size() - 3, revenueValues.size())
                    .stream()
                    .mapToDouble(Double::doubleValue)
                    .average()
                    .orElse(0);

            List<String> forecastMonths = new ArrayList<>();
            List<Double> forecastValues = new ArrayList<>();

            for (int i = 1; i <= 3; i++) {
                LocalDateTime forecastMonth = now.plusMonths(i);
                forecastMonths.add(forecastMonth.format(DateTimeFormatter.ofPattern("MMM yyyy")));
                forecastValues.add(lastThreeMonthAvg * (1 + (i * 0.05))); // 5% growth assumption
            }

            forecast.put("forecastMonths", forecastMonths);
            forecast.put("forecastValues", forecastValues);
            forecast.put("growthRate", 0.05); // 5% assumed growth
        }

        forecast.put("historicalData", monthlyRevenue);
        forecast.put("seasonalityPattern", detectSeasonality(revenueValues));

        return forecast;
    }

    private double calculateInventoryTurnover() {
        // Simplified calculation
        LocalDateTime yearAgo = LocalDateTime.now().minusYears(1);
        Double annualRevenue = orderRepository.getRevenueBetweenDates(yearAgo, LocalDateTime.now());

        List<Object[]> inventoryValue = inventoryRepository.getInventorySummaryByCategory();
        double avgInventoryValue = inventoryValue.stream()
                .mapToDouble(arr -> (Double) arr[2])
                .average()
                .orElse(0);

        return avgInventoryValue > 0 ? annualRevenue / avgInventoryValue : 0;
    }

    private double calculateAvgProcessingTime() {
        List<Order> deliveredOrders = orderRepository.findByStatus(Order.OrderStatus.DELIVERED);

        double totalProcessingTime = deliveredOrders.stream()
                .filter(o -> o.getOrderDate() != null && o.getDeliveredDate() != null)
                .mapToLong(o -> java.time.Duration.between(o.getOrderDate(), o.getDeliveredDate()).toHours())
                .average()
                .orElse(0);

        return totalProcessingTime;
    }

    private double calculateInventoryAccuracy() {
        // This would typically involve comparing system records with physical counts
        // For now, return a placeholder value
        return 98.5; // 98.5% accuracy
    }

    private String detectSeasonality(List<Double> revenueValues) {
        if (revenueValues.size() < 12) return "Insufficient data";

        // Simple seasonality detection
        double q1Avg = revenueValues.subList(0, 3).stream().mapToDouble(Double::doubleValue).average().orElse(0);
        double q2Avg = revenueValues.subList(3, 6).stream().mapToDouble(Double::doubleValue).average().orElse(0);
        double q3Avg = revenueValues.subList(6, 9).stream().mapToDouble(Double::doubleValue).average().orElse(0);
        double q4Avg = revenueValues.subList(9, 12).stream().mapToDouble(Double::doubleValue).average().orElse(0);

        double max = Math.max(Math.max(q1Avg, q2Avg), Math.max(q3Avg, q4Avg));
        double min = Math.min(Math.min(q1Avg, q2Avg), Math.min(q3Avg, q4Avg));

        double variation = (max - min) / max * 100;

        if (variation > 30) return "High seasonality";
        else if (variation > 15) return "Moderate seasonality";
        else return "Low seasonality";
    }
}
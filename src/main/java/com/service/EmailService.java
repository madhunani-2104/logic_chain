package com.logichain.service;

import com.logichain.entity.Inventory;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class EmailService {

    public void sendLowStockAlert(Inventory inventory, String message) {
        // In a real application, this would send an email
        // For now, we'll just log it
        log.info("LOW STOCK ALERT EMAIL:");
        log.info("To: warehouse-manager@logichain.com");
        log.info("Subject: Low Stock Alert");
        log.info("Message: {}", message);
    }

    public void sendOrderConfirmation(String customerEmail, String orderNumber) {
        log.info("Order confirmation sent to {} for order {}", customerEmail, orderNumber);
    }

    public void sendShipmentNotification(String customerEmail, String trackingNumber) {
        log.info("Shipment notification sent to {} with tracking {}", customerEmail, trackingNumber);
    }
}
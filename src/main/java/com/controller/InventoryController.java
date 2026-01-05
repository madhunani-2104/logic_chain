package com.logichain.controller;

import com.logichain.entity.Inventory;
import com.logichain.service.InventoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inventory")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryService inventoryService;

    @GetMapping
    public ResponseEntity<List<Inventory>> getAllInventory() {
        return ResponseEntity.ok(inventoryService.getAllInventory());
    }

    @GetMapping("/warehouse/{warehouseId}")
    public ResponseEntity<List<Inventory>> getInventoryByWarehouse(@PathVariable Long warehouseId) {
        return ResponseEntity.ok(inventoryService.getInventoryByWarehouse(warehouseId));
    }

    @PutMapping("/stock/{productId}/{warehouseId}")
    public ResponseEntity<Inventory> updateStock(
            @PathVariable Long productId,
            @PathVariable Long warehouseId,
            @RequestParam Integer quantity,
            @RequestParam String action) {
        return ResponseEntity.ok(inventoryService.updateStock(productId, warehouseId, quantity, action));
    }
}
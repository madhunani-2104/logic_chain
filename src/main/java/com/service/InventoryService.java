package com.logichain.service;

import com.logichain.entity.Inventory;
import com.logichain.entity.Product;
import com.logichain.entity.Warehouse;
import com.logichain.repository.InventoryRepository;
import com.logichain.repository.ProductRepository;
import com.logichain.repository.WarehouseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class InventoryService {
    private final InventoryRepository inventoryRepository;
    private final ProductRepository productRepository;
    private final WarehouseRepository warehouseRepository;

    public List<Inventory> getAllInventory() {
        return inventoryRepository.findAll();
    }

    public Inventory getInventoryById(Long id) {
        return inventoryRepository.findById(id).orElse(null);
    }

    public List<Inventory> getInventoryByWarehouse(Long warehouseId) {
        Warehouse warehouse = warehouseRepository.findById(warehouseId).orElse(null);
        if (warehouse == null) return List.of();
        return inventoryRepository.findByWarehouse(warehouse);
    }

    @Transactional
    public Inventory updateStock(Long productId, Long warehouseId, Integer quantity, String action) {
        Product product = productRepository.findById(productId).orElse(null);
        Warehouse warehouse = warehouseRepository.findById(warehouseId).orElse(null);

        if (product == null || warehouse == null) {
            throw new RuntimeException("Product or Warehouse not found");
        }

        Inventory inventory = inventoryRepository.findByProductAndWarehouse(product, warehouse)
                .orElse(Inventory.builder()
                        .product(product)
                        .warehouse(warehouse)
                        .quantity(0)
                        .build());

        switch (action.toUpperCase()) {
            case "ADD":
                inventory.setQuantity(inventory.getQuantity() + quantity);
                break;
            case "REMOVE":
                inventory.setQuantity(inventory.getQuantity() - quantity);
                if (inventory.getQuantity() < 0) {
                    throw new RuntimeException("Cannot remove more stock than available");
                }
                break;
            case "SET":
                inventory.setQuantity(quantity);
                break;
            default:
                throw new RuntimeException("Invalid action. Use ADD, REMOVE, or SET");
        }

        inventory.setLastStockTake(LocalDateTime.now());
        return inventoryRepository.save(inventory);
    }
}
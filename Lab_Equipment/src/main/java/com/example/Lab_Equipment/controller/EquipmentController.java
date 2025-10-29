package com.example.Lab_Equipment.controller;

import com.example.Lab_Equipment.entity.Equipment;
import com.example.Lab_Equipment.service.EquipmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/equipment")

public class EquipmentController {
    
    @Autowired
    private EquipmentService equipmentService;
    
    @GetMapping
    public List<Equipment> getAllEquipment() {
        return equipmentService.getAllEquipment();
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Equipment> getEquipmentById(@PathVariable Long id) {
        Optional<Equipment> equipment = equipmentService.getEquipmentById(id);
        return equipment.map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }
    
    @PostMapping
    public ResponseEntity<?> createEquipment(@RequestBody Equipment equipment) {
        try {
            if (equipment.getName() == null || equipment.getName().trim().isEmpty()) {
                return ResponseEntity.badRequest().body("Equipment name is required");
            }
            if (equipment.getCategory() == null || equipment.getCategory().trim().isEmpty()) {
                return ResponseEntity.badRequest().body("Equipment category is required");
            }
            return ResponseEntity.ok(equipmentService.saveEquipment(equipment));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error creating equipment: " + e.getMessage());
        }
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<Equipment> updateEquipment(@PathVariable Long id, @RequestBody Equipment equipment) {
        if (equipmentService.getEquipmentById(id).isPresent()) {
            equipment.setId(id);
            return ResponseEntity.ok(equipmentService.saveEquipment(equipment));
        }
        return ResponseEntity.notFound().build();
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEquipment(@PathVariable Long id) {
        if (equipmentService.getEquipmentById(id).isPresent()) {
            equipmentService.deleteEquipment(id);
            return ResponseEntity.ok().build();
        }
        return ResponseEntity.notFound().build();
    }
    
    @GetMapping("/available")
    public List<Equipment> getAvailableEquipment() {
        return equipmentService.getAvailableEquipment();
    }
    
    @GetMapping("/category/{category}")
    public List<Equipment> getEquipmentByCategory(@PathVariable String category) {
        return equipmentService.getEquipmentByCategory(category);
    }
    
    @GetMapping("/search")
    public List<Equipment> searchEquipment(@RequestParam String name) {
        return equipmentService.searchEquipmentByName(name);
    }
    
    @PutMapping("/{id}/status")
    public ResponseEntity<Equipment> updateEquipmentStatus(@PathVariable Long id, @RequestParam Equipment.EquipmentStatus status) {
        try {
            Equipment updated = equipmentService.updateEquipmentStatus(id, status);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
}

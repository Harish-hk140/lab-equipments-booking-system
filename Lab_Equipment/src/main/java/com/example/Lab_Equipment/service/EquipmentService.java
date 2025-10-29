package com.example.Lab_Equipment.service;

import com.example.Lab_Equipment.entity.Equipment;
import com.example.Lab_Equipment.repository.EquipmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

@Service
public class EquipmentService {
    
    @Autowired
    private EquipmentRepository equipmentRepository;
    
    public List<Equipment> getAllEquipment() {
        return equipmentRepository.findAll();
    }
    
    public Optional<Equipment> getEquipmentById(Long id) {
        return equipmentRepository.findById(id);
    }
    
    @Transactional
    public Equipment saveEquipment(Equipment equipment) {
        return equipmentRepository.save(equipment);
    }
    
    @Transactional
    public void deleteEquipment(Long id) {
        equipmentRepository.deleteById(id);
    }
    
    public List<Equipment> getAvailableEquipment() {
        return equipmentRepository.findByStatus(Equipment.EquipmentStatus.AVAILABLE);
    }
    
    public List<Equipment> getEquipmentByCategory(String category) {
        return equipmentRepository.findByCategory(category);
    }
    
    public List<Equipment> searchEquipmentByName(String name) {
        return equipmentRepository.findByNameContainingIgnoreCase(name);
    }
    
    @Transactional
    public Equipment updateEquipmentStatus(Long id, Equipment.EquipmentStatus status) {
        Optional<Equipment> equipment = equipmentRepository.findById(id);
        if (equipment.isPresent()) {
            Equipment eq = equipment.get();
            eq.setStatus(status);
            return equipmentRepository.save(eq);
        }
        throw new RuntimeException("Equipment not found with id: " + id);
    }
}

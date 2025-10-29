package com.example.Lab_Equipment.repository;

import com.example.Lab_Equipment.entity.Equipment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface EquipmentRepository extends JpaRepository<Equipment, Long> {
    
    List<Equipment> findByStatus(Equipment.EquipmentStatus status);
    
    List<Equipment> findByCategory(String category);
    
    List<Equipment> findByNameContainingIgnoreCase(String name);
    
    List<Equipment> findByLocation(String location);
}

package com.example.Lab_Equipment.repository;

import com.example.Lab_Equipment.entity.Booking;
import com.example.Lab_Equipment.entity.Equipment;
import com.example.Lab_Equipment.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {
    
    List<Booking> findByUser(User user);
    
    List<Booking> findByEquipment(Equipment equipment);
    
    List<Booking> findByStatus(Booking.BookingStatus status);
    
    @Query("SELECT b FROM Booking b WHERE b.equipment = :equipment AND (b.status = 'PENDING' OR b.status = 'APPROVED') AND ((b.startTime <= :endTime AND b.endTime >= :startTime))")
    List<Booking> findConflictingBookings(@Param("equipment") Equipment equipment, @Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);
    
    List<Booking> findByStartTimeBetween(LocalDateTime start, LocalDateTime end);
}

package com.example.Lab_Equipment.service;

import com.example.Lab_Equipment.entity.Booking;
import com.example.Lab_Equipment.entity.Equipment;
import com.example.Lab_Equipment.entity.User;
import com.example.Lab_Equipment.repository.BookingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class BookingService {
    
    @Autowired
    private BookingRepository bookingRepository;
    
    @Autowired
    private EquipmentService equipmentService;
    
    public List<Booking> getAllBookings() {
        return bookingRepository.findAll();
    }
    
    public Optional<Booking> getBookingById(Long id) {
        return bookingRepository.findById(id);
    }
    
    @Transactional
    public Booking createBooking(Booking booking) {
        if (hasConflict(booking.getEquipment(), booking.getStartTime(), booking.getEndTime())) {
            throw new RuntimeException("Equipment is already booked for the requested time period");
        }
        
        booking.setCreatedAt(LocalDateTime.now());
        Booking savedBooking = bookingRepository.save(booking);
        
        // Update equipment status
        if (booking.getStatus() == Booking.BookingStatus.APPROVED) {
            equipmentService.updateEquipmentStatus(booking.getEquipment().getId(), Equipment.EquipmentStatus.BOOKED);
        }
        
        return savedBooking;
    }
    
    @Transactional
    public Booking updateBookingStatus(Long id, Booking.BookingStatus status) {
        Optional<Booking> bookingOpt = bookingRepository.findById(id);
        if (bookingOpt.isPresent()) {
            Booking booking = bookingOpt.get();
            booking.setStatus(status);
            
            // Update equipment status based on booking status
            if (status == Booking.BookingStatus.APPROVED) {
                equipmentService.updateEquipmentStatus(booking.getEquipment().getId(), Equipment.EquipmentStatus.BOOKED);
            } else if (status == Booking.BookingStatus.COMPLETED || status == Booking.BookingStatus.CANCELLED) {
                equipmentService.updateEquipmentStatus(booking.getEquipment().getId(), Equipment.EquipmentStatus.AVAILABLE);
            }
            
            return bookingRepository.save(booking);
        }
        throw new RuntimeException("Booking not found with id: " + id);
    }
    
    public List<Booking> getBookingsByUser(User user) {
        return bookingRepository.findByUser(user);
    }
    
    public List<Booking> getBookingsByEquipment(Equipment equipment) {
        return bookingRepository.findByEquipment(equipment);
    }
    
    public List<Booking> getPendingBookings() {
        return bookingRepository.findByStatus(Booking.BookingStatus.PENDING);
    }
    
    @Transactional
    public void deleteBooking(Long id) {
        Optional<Booking> booking = bookingRepository.findById(id);
        if (booking.isPresent()) {
            equipmentService.updateEquipmentStatus(booking.get().getEquipment().getId(), Equipment.EquipmentStatus.AVAILABLE);
        }
        bookingRepository.deleteById(id);
    }
    
    private boolean hasConflict(Equipment equipment, LocalDateTime startTime, LocalDateTime endTime) {
        List<Booking> conflictingBookings = bookingRepository.findConflictingBookings(equipment, startTime, endTime);
        return !conflictingBookings.isEmpty();
    }
}

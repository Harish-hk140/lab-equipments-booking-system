package com.example.Lab_Equipment.controller;

import com.example.Lab_Equipment.entity.Booking;
import com.example.Lab_Equipment.entity.Equipment;
import com.example.Lab_Equipment.entity.User;
import com.example.Lab_Equipment.service.BookingService;
import com.example.Lab_Equipment.service.EquipmentService;
import com.example.Lab_Equipment.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/bookings")
@CrossOrigin(origins = "*")
public class BookingController {
    
    @Autowired
    private BookingService bookingService;
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private EquipmentService equipmentService;
    
    @GetMapping
    public List<Booking> getAllBookings() {
        return bookingService.getAllBookings();
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Booking> getBookingById(@PathVariable Long id) {
        Optional<Booking> booking = bookingService.getBookingById(id);
        return booking.map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }
    
    @PostMapping
    public ResponseEntity<?> createBooking(@RequestBody Booking booking) {
        try {
            if (booking.getEquipment() == null || booking.getUser() == null) {
                return ResponseEntity.badRequest().body("Equipment and User are required");
            }
            Booking created = bookingService.createBooking(booking);
            return ResponseEntity.ok(created);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    @PutMapping("/{id}/status")
    public ResponseEntity<Booking> updateBookingStatus(@PathVariable Long id, @RequestParam Booking.BookingStatus status) {
        try {
            Booking updated = bookingService.updateBookingStatus(id, status);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBooking(@PathVariable Long id) {
        if (bookingService.getBookingById(id).isPresent()) {
            bookingService.deleteBooking(id);
            return ResponseEntity.ok().build();
        }
        return ResponseEntity.notFound().build();
    }
    
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Booking>> getBookingsByUser(@PathVariable Long userId) {
        Optional<User> user = userService.getUserById(userId);
        if (user.isPresent()) {
            return ResponseEntity.ok(bookingService.getBookingsByUser(user.get()));
        }
        return ResponseEntity.notFound().build();
    }
    
    @GetMapping("/equipment/{equipmentId}")
    public ResponseEntity<List<Booking>> getBookingsByEquipment(@PathVariable Long equipmentId) {
        Optional<Equipment> equipment = equipmentService.getEquipmentById(equipmentId);
        if (equipment.isPresent()) {
            return ResponseEntity.ok(bookingService.getBookingsByEquipment(equipment.get()));
        }
        return ResponseEntity.notFound().build();
    }
    
    @GetMapping("/pending")
    public List<Booking> getPendingBookings() {
        return bookingService.getPendingBookings();
    }
}

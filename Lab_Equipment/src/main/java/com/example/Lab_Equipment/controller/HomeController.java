package com.example.Lab_Equipment.controller;

import com.example.Lab_Equipment.entity.Equipment;
import com.example.Lab_Equipment.entity.Booking;
import com.example.Lab_Equipment.entity.User;
import com.example.Lab_Equipment.service.EquipmentService;
import com.example.Lab_Equipment.service.BookingService;
import com.example.Lab_Equipment.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;


@Controller
public class HomeController {
    
    @Autowired
    private EquipmentService equipmentService;
    
    @Autowired
    private BookingService bookingService;
    
    @Autowired
    private UserService userService;
    
    @GetMapping("/")
    public String index() {
        return "index";
    }
    
    @GetMapping("/equipment")
    public String equipment(Model model) {
        try {
            model.addAttribute("equipmentList", equipmentService.getAllEquipment());
            model.addAttribute("newEquipment", new Equipment());
        } catch (Exception e) {
            model.addAttribute("equipmentList", java.util.Collections.emptyList());
            model.addAttribute("newEquipment", new Equipment());
        }
        return "equipment";
    }
    
    @PostMapping("/equipment/add")
    public String addEquipment(@ModelAttribute Equipment equipment, RedirectAttributes redirectAttributes) {
        try {
            if (equipment.getName() == null || equipment.getName().trim().isEmpty()) {
                redirectAttributes.addFlashAttribute("error", "Equipment name is required");
                return "redirect:/equipment";
            }
            equipmentService.saveEquipment(equipment);
            redirectAttributes.addFlashAttribute("success", "Equipment added successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error adding equipment: " + e.getMessage());
        }
        return "redirect:/equipment";
    }
    
    @PostMapping("/equipment/delete/{id}")
    public String deleteEquipment(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            equipmentService.deleteEquipment(id);
            redirectAttributes.addFlashAttribute("success", "Equipment deleted successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error deleting equipment");
        }
        return "redirect:/equipment";
    }
    

    
    @GetMapping("/bookings")
    public String bookings(Model model) {
        try {
            model.addAttribute("bookingList", bookingService.getAllBookings());
            model.addAttribute("equipmentList", equipmentService.getAllEquipment());
            model.addAttribute("userList", userService.getAllUsers());
            model.addAttribute("newBooking", new Booking());
        } catch (Exception e) {
            model.addAttribute("bookingList", java.util.Collections.emptyList());
            model.addAttribute("equipmentList", java.util.Collections.emptyList());
            model.addAttribute("userList", java.util.Collections.emptyList());
            model.addAttribute("newBooking", new Booking());
        }
        return "bookings";
    }
    
    @PostMapping("/bookings/delete/{id}")
    public String deleteBooking(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            bookingService.deleteBooking(id);
            redirectAttributes.addFlashAttribute("success", "Booking deleted successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error deleting booking");
        }
        return "redirect:/bookings";
    }
    
    @GetMapping("/users")
    public String users(Model model) {
        try {
            model.addAttribute("userList", userService.getAllUsers());
            model.addAttribute("newUser", new User());
        } catch (Exception e) {
            model.addAttribute("userList", java.util.Collections.emptyList());
            model.addAttribute("newUser", new User());
        }
        return "users";
    }
    
    @PostMapping("/users/add")
    public String addUser(@ModelAttribute User user, RedirectAttributes redirectAttributes) {
        try {
            if (user.getUsername() == null || user.getUsername().trim().isEmpty()) {
                redirectAttributes.addFlashAttribute("error", "Username is required");
                return "redirect:/users";
            }
            if (user.getEmail() == null || user.getEmail().trim().isEmpty()) {
                redirectAttributes.addFlashAttribute("error", "Email is required");
                return "redirect:/users";
            }
            userService.saveUser(user);
            redirectAttributes.addFlashAttribute("success", "User added successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error adding user: " + e.getMessage());
        }
        return "redirect:/users";
    }
    
    @PostMapping("/users/delete/{id}")
    public String deleteUser(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            userService.deleteUser(id);
            redirectAttributes.addFlashAttribute("success", "User deleted successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error deleting user");
        }
        return "redirect:/users";
    }
    
    @PostMapping("/bookings/add")
    public String addBooking(@RequestParam Long equipmentId, @RequestParam Long userId, 
                           @RequestParam String startTime, @RequestParam String endTime,
                           @RequestParam(required = false) String purpose, 
                           @RequestParam(required = false) String notes,
                           RedirectAttributes redirectAttributes) {
        try {
            Booking booking = new Booking();
            booking.setEquipment(equipmentService.getEquipmentById(equipmentId).orElse(null));
            booking.setUser(userService.getUserById(userId).orElse(null));
            booking.setStartTime(java.time.LocalDateTime.parse(startTime));
            booking.setEndTime(java.time.LocalDateTime.parse(endTime));
            booking.setPurpose(purpose);
            booking.setNotes(notes);
            booking.setStatus(Booking.BookingStatus.PENDING);
            
            bookingService.createBooking(booking);
            redirectAttributes.addFlashAttribute("success", "Booking created successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error creating booking: " + e.getMessage());
        }
        return "redirect:/bookings";
    }
}
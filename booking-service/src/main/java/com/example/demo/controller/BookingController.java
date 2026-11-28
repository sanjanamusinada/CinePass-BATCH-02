
package com.example.demo.controller;

import java.util.List;

import jakarta.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import com.example.demo.entity.Booking;
import com.example.demo.service.BookingService;

@RestController
@RequestMapping("/bookings")
public class BookingController {

    @Autowired
    private BookingService bookingService;

    @Value("${server.port}")
    private String port;

    // Add instance information to the response
    private void addInstanceHeader(HttpServletResponse response) {
        response.setHeader(
            "X-Service-Instance",
            "Booking Service - Port " + port
        );
    }

    // Check which instance handles the request
    @GetMapping("/instance")
    public String getInstance() {
        return "Request handled by Booking Service on port: " + port;
    }

    // CREATE BOOKING
    @PostMapping
    public Booking createBooking(
            @ModelAttribute Booking booking,
            HttpServletResponse response) {

        addInstanceHeader(response);
        return bookingService.createBooking(booking);
    }

    // READ ALL BOOKINGS
    @GetMapping
    public List<Booking> getAllBookings(HttpServletResponse response) {

        addInstanceHeader(response);
        return bookingService.getAllBookings();
    }

    // READ BOOKING BY ID
    @GetMapping("/{id}")
    public Booking getBookingById(
            @PathVariable Long id,
            HttpServletResponse response) {

        addInstanceHeader(response);
        return bookingService.getBookingById(id);
    }

    // UPDATE BOOKING
    @PutMapping("/{id}")
    public Booking updateBooking(
            @PathVariable Long id,
            @ModelAttribute Booking booking,
            HttpServletResponse response) {

        addInstanceHeader(response);
        return bookingService.updateBooking(id, booking);
    }

    // DELETE BOOKING
    @DeleteMapping("/{id}")
    public String deleteBooking(
            @PathVariable Long id,
            HttpServletResponse response) {

        addInstanceHeader(response);
        return bookingService.deleteBooking(id);
    }

    // CANCEL BOOKING
    @PutMapping("/cancel/{id}")
    public String cancelBooking(
            @PathVariable Long id,
            HttpServletResponse response) {

        addInstanceHeader(response);
        return bookingService.cancelBooking(id);
    }
}

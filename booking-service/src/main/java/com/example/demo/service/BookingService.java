
package com.example.demo.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.example.demo.entity.Booking;
import com.example.demo.model.Show;
import com.example.demo.repository.BookingRepository;

@Service
public class BookingService {

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private RestTemplate restTemplate;

    private final String SHOW_URL = "http://SHOW-SERVICE/shows/";

    // CREATE BOOKING
    public Booking createBooking(Booking booking) {

        if (booking.getShowId() == null ||
            booking.getNumberOfSeats() <= 0) {
            throw new RuntimeException("Invalid booking details");
        }

        Show show = restTemplate.getForObject(
                SHOW_URL + booking.getShowId(), Show.class);

        if (show == null) {
            throw new RuntimeException("Show not found");
        }

        if (show.getAvailableSeats() == null ||
            show.getAvailableSeats() < booking.getNumberOfSeats()) {
            throw new RuntimeException("Not enough seats available");
        }

        double total = show.getTicketPrice() * booking.getNumberOfSeats();

        show.setAvailableSeats(
                show.getAvailableSeats() - booking.getNumberOfSeats());

        restTemplate.put(SHOW_URL + booking.getShowId(), show);

        booking.setTotalAmount(total);
        booking.setBookingStatus("CONFIRMED");
        booking.setBookingDate(LocalDateTime.now());

        return bookingRepository.save(booking);
    }

    // READ ALL BOOKINGS
    public List<Booking> getAllBookings() {
        return bookingRepository.findAll();
    }

    // READ BOOKING BY ID
    public Booking getBookingById(Long id) {
        return bookingRepository.findById(id).orElse(null);
    }

    // UPDATE BOOKING
    // Supports changing Show ID, customer details and seat count
    public Booking updateBooking(Long id, Booking updatedBooking) {

        Booking existing = bookingRepository.findById(id).orElse(null);

        if (existing == null) {
            throw new RuntimeException("Booking not found");
        }

        if (!"CONFIRMED".equals(existing.getBookingStatus())) {
            throw new RuntimeException(
                    "Only confirmed bookings can be updated");
        }

        if (updatedBooking.getShowId() == null ||
            updatedBooking.getNumberOfSeats() <= 0) {
            throw new RuntimeException("Invalid booking details");
        }

        // Get old show details
        Show oldShow = restTemplate.getForObject(
                SHOW_URL + existing.getShowId(), Show.class);

        if (oldShow == null) {
            throw new RuntimeException("Old show not found");
        }

        // Get new show details
        Show newShow = restTemplate.getForObject(
                SHOW_URL + updatedBooking.getShowId(), Show.class);

        if (newShow == null) {
            throw new RuntimeException("New show not found");
        }

        int oldSeats = existing.getNumberOfSeats();
        int newSeats = updatedBooking.getNumberOfSeats();

        // CASE 1: Same show, only seat count changes
        if (existing.getShowId().equals(updatedBooking.getShowId())) {

            int difference = newSeats - oldSeats;

            if (difference > 0 &&
                newShow.getAvailableSeats() < difference) {
                throw new RuntimeException(
                        "Not enough seats available");
            }

            newShow.setAvailableSeats(
                    newShow.getAvailableSeats() - difference);

            restTemplate.put(
                    SHOW_URL + existing.getShowId(), newShow);
        }

        // CASE 2: Show ID changes
        else {

            // Check new show availability first
            if (newShow.getAvailableSeats() == null ||
                newShow.getAvailableSeats() < newSeats) {
                throw new RuntimeException(
                        "Not enough seats in the new show");
            }

            // Restore seats in old show
            oldShow.setAvailableSeats(
                    oldShow.getAvailableSeats() + oldSeats);

            restTemplate.put(
                    SHOW_URL + existing.getShowId(), oldShow);

            // Reserve seats in new show
            newShow.setAvailableSeats(
                    newShow.getAvailableSeats() - newSeats);

            restTemplate.put(
                    SHOW_URL + updatedBooking.getShowId(), newShow);
        }

        // Update booking information
        existing.setShowId(updatedBooking.getShowId());
        existing.setCustomerName(updatedBooking.getCustomerName());
        existing.setCustomerEmail(updatedBooking.getCustomerEmail());
        existing.setNumberOfSeats(newSeats);

        // Calculate new total using the new show's ticket price
        existing.setTotalAmount(
                newShow.getTicketPrice() * newSeats);

        return bookingRepository.save(existing);
    }

    // DELETE BOOKING
    public String deleteBooking(Long id) {

        Booking booking = bookingRepository.findById(id).orElse(null);

        if (booking == null) {
            return "Booking not found";
        }

        // Restore seats if booking is still confirmed
        if ("CONFIRMED".equals(booking.getBookingStatus())) {

            Show show = restTemplate.getForObject(
                    SHOW_URL + booking.getShowId(), Show.class);

            if (show == null) {
                throw new RuntimeException("Show not found");
            }

            show.setAvailableSeats(
                    show.getAvailableSeats() + booking.getNumberOfSeats());

            restTemplate.put(
                    SHOW_URL + booking.getShowId(), show);
        }

        bookingRepository.delete(booking);

        return "Booking deleted successfully";
    }

    // CANCEL BOOKING
    public String cancelBooking(Long id) {

        Booking booking = bookingRepository.findById(id).orElse(null);

        if (booking == null) {
            return "Booking not found";
        }

        if ("CANCELLED".equals(booking.getBookingStatus())) {
            return "Booking already cancelled";
        }

        Show show = restTemplate.getForObject(
                SHOW_URL + booking.getShowId(), Show.class);

        if (show == null) {
            throw new RuntimeException("Show not found");
        }

        show.setAvailableSeats(
                show.getAvailableSeats() + booking.getNumberOfSeats());

        restTemplate.put(
                SHOW_URL + booking.getShowId(), show);

        booking.setBookingStatus("CANCELLED");

        bookingRepository.save(booking);

        return "Booking cancelled successfully";
    }
}

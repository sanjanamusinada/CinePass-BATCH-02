
package com.example.demo.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import com.example.demo.model.Show;
import com.example.demo.repository.ShowRepository;

@RestController
@RequestMapping("/shows")
public class ShowController {

    @Autowired
    private ShowRepository showRepository;

    @Value("${server.port}")
    private String port;

    // Check which Show Service instance handles the request
    @GetMapping("/instance")
    public String getInstance() {
        return "Request handled by Show Service on port: " + port;
    }

    @PostMapping
    public Show addShow(@RequestBody Show show) {
        return showRepository.save(show);
    }

    @GetMapping
    public List<Show> getAllShows() {
        return showRepository.findAll();
    }

    @GetMapping("/{id}")
    public Show getShowById(@PathVariable Long id) {
        return showRepository.findById(id)
                .orElse(null);
    }

    @PutMapping("/{id}")
    public Show updateShow(@PathVariable Long id, @RequestBody Show show) {

        Show existingShow = showRepository.findById(id)
                .orElse(null);

        if (existingShow == null) {
            return null;
        }

        existingShow.setMovieId(show.getMovieId());
        existingShow.setTheaterName(show.getTheaterName());
        existingShow.setShowDate(show.getShowDate());
        existingShow.setShowTime(show.getShowTime());
        existingShow.setTotalSeats(show.getTotalSeats());
        existingShow.setAvailableSeats(show.getAvailableSeats());
        existingShow.setTicketPrice(show.getTicketPrice());

        return showRepository.save(existingShow);
    }

    @DeleteMapping("/{id}")
    public String deleteShow(@PathVariable Long id) {
        showRepository.deleteById(id);
        return "Show deleted successfully";
    }
}

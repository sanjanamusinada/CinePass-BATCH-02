package com.example.demo.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import com.example.demo.model.Movie;
import com.example.demo.repository.MovieRepository;

@RestController
@RequestMapping("/movies")
public class MovieController {

    @Autowired
    private MovieRepository movieRepository;

    // Get the port number of this Movie Service instance
    @Value("${server.port}")
    private String serverPort;

    // Add a movie
    @PostMapping
    public Movie addMovie(@RequestBody Movie movie) {
        return movieRepository.save(movie);
    }

    // Get all movies
    @GetMapping
    public List<Movie> getAllMovies() {
        return movieRepository.findAll();
    }

    // Get movie by numeric ID
    @GetMapping("/{id:[0-9]+}")
    public Movie getMovieById(@PathVariable Long id) {
        return movieRepository.findById(id).orElse(null);
    }

    // Update movie by numeric ID
    @PutMapping("/{id:[0-9]+}")
    public Movie updateMovie(
            @PathVariable Long id,
            @RequestBody Movie updatedMovie) {

        return movieRepository.findById(id)
                .map(movie -> {
                    movie.setTitle(updatedMovie.getTitle());
                    movie.setLanguage(updatedMovie.getLanguage());
                    movie.setGenre(updatedMovie.getGenre());
                    movie.setDuration(updatedMovie.getDuration());

                    return movieRepository.save(movie);
                })
                .orElse(null);
    }

    // Identify which Movie Service instance handled the request
    @GetMapping("/instance")
    public String getInstance() {
        return "Request handled by Service on port: " + serverPort;
    }

    // Delete movie by numeric ID
    @DeleteMapping("/{id:[0-9]+}")
    public String deleteMovie(@PathVariable Long id) {
        movieRepository.deleteById(id);
        return "Movie deleted successfully";
    }
}

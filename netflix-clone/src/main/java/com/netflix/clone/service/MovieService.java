package com.netflix.clone.service;

import com.netflix.clone.model.Movie;
import com.netflix.clone.repository.MovieRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MovieService {

    @Autowired
    private MovieRepository movieRepository;

    // Get all movies
    public List<Movie> getAllMovies() {
        return movieRepository.findAll();
    }

    // Save a new movie
    public Movie saveMovie(Movie movie) {
        return movieRepository.save(movie);
    }

    // Find by ID
    public Movie getMovieById(Long id) {
        return movieRepository.findById(id).orElse(null);
    }

    // Delete by ID
    public void deleteMovie(Long id) {
        movieRepository.deleteById(id);
    }
}

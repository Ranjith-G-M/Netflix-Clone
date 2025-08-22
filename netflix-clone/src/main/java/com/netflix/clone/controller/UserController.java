package com.netflix.clone.controller;

import com.netflix.clone.model.Movie;
import com.netflix.clone.model.User;
import com.netflix.clone.model.WishList;
import com.netflix.clone.repository.MovieRepository;
import com.netflix.clone.repository.UserRepository;
import com.netflix.clone.repository.WishListRepository;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
public class UserController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private WishListRepository wishlistRepository;

    @Autowired
    private MovieRepository movieRepository;

    // 👤 User Registration
    @PostMapping("/register")
    public void register(@RequestParam String username,
                         @RequestParam String password,
                         HttpServletResponse response) throws Exception {
        if (userRepository.findByUsername(username) != null) {
            response.sendRedirect("/register.html?error=exists");
        } else {
            userRepository.save(new User(username, password));
            response.sendRedirect("/login.html?success=true");
        }
    }

    // 🔐 User Login
    @PostMapping("/login")
    public void login(@RequestParam String username,
                      @RequestParam String password,
                      HttpServletRequest request,
                      HttpServletResponse response) throws Exception {
        User user = userRepository.findByUsername(username);
        if (user != null && user.getPassword().equals(password)) {
            request.getSession().setAttribute("username", username);
            response.sendRedirect("/index.html");
        } else {
            response.sendRedirect("/login.html?error=true");
        }
    }

    // ➕ Add movie to wishlist
    @PostMapping("/wishlist/add")
    @ResponseBody
    public ResponseEntity<String> addToWishlist(@RequestParam Long movieId, HttpServletRequest request) {
        String username = (String) request.getSession().getAttribute("username");
        if (username == null) {
            return ResponseEntity.status(401).body("Not logged in");
        }

        User user = userRepository.findByUsername(username);
        Movie movie = movieRepository.findById(movieId).orElse(null);
        if (user == null || movie == null) {
            return ResponseEntity.badRequest().body("Invalid user or movie");
        }

        // Prevent duplicates
        if (wishlistRepository.findByUserAndMovie(user, movie) != null) {
            return ResponseEntity.badRequest().body("Already in wishlist");
        }

        wishlistRepository.save(new WishList(user, movie));
        return ResponseEntity.ok("Added to wishlist");
    }

    // ❌ Remove movie from wishlist
    @PostMapping("/wishlist/remove")
    @ResponseBody
    public ResponseEntity<String> removeFromWishlist(@RequestParam Long movieId, HttpServletRequest request) {
        String username = (String) request.getSession().getAttribute("username");
        if (username == null) {
            return ResponseEntity.status(401).body("Not logged in");
        }

        User user = userRepository.findByUsername(username);
        Movie movie = movieRepository.findById(movieId).orElse(null);
        if (user == null || movie == null) {
            return ResponseEntity.badRequest().body("Invalid user or movie");
        }

        WishList item = wishlistRepository.findByUserAndMovie(user, movie);
        if (item != null) {
            wishlistRepository.delete(item);
            return ResponseEntity.ok("Removed from wishlist");
        }

        return ResponseEntity.status(404).body("Movie not found in wishlist");
    }

    // 📄 View wishlist
    @GetMapping("/wishlist")
    @ResponseBody
    public ResponseEntity<List<Movie>> getWishlist(HttpServletRequest request) {
        String username = (String) request.getSession().getAttribute("username");
        if (username == null) {
            return ResponseEntity.status(401).build();
        }

        User user = userRepository.findByUsername(username);
        List<WishList> items = wishlistRepository.findByUser(user);
        List<Movie> movies = items.stream().map(WishList::getMovie).toList();

        return ResponseEntity.ok(movies);
    }
}

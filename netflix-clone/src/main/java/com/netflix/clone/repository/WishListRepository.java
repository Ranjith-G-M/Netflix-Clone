package com.netflix.clone.repository;

import com.netflix.clone.model.Movie;
import com.netflix.clone.model.User;
import com.netflix.clone.model.WishList;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface WishListRepository extends JpaRepository<WishList, Long> {
    List<WishList> findByUser(User user);
    WishList findByUserAndMovie(User user, Movie movie); // Required for removing
}

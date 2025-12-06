package com.example.CulinaryBlog.repository;

import com.example.CulinaryBlog.model.Person;
import com.example.CulinaryBlog.model.Rating;
import com.example.CulinaryBlog.model.Recipe;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RatingRepository extends JpaRepository<Rating, Integer> {
    void deleteByUserAndRecipe(Person user, Recipe recipe);

}
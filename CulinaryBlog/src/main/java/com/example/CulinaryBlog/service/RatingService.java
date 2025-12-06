package com.example.CulinaryBlog.service;

import com.example.CulinaryBlog.model.Person;
import com.example.CulinaryBlog.model.Rating;
import com.example.CulinaryBlog.model.Recipe;
import com.example.CulinaryBlog.repository.RatingRepository;
import org.springframework.stereotype.Service;

@Service
public class RatingService {
    public final RatingRepository ratingRepository;

    public RatingService(RatingRepository ratingRepository) {
        this.ratingRepository = ratingRepository;
    }
    public void saveOrUpdateRating
            (Person user, Recipe recipe, Integer score) {
        // Удаляем старую оценку
        ratingRepository.deleteByUserAndRecipe(user, recipe);

        // Создаём и сохраняем новую
        Rating rating = new Rating();
        rating.setUser(user);
        rating.setRecipe(recipe);
        rating.setScore(score);
        ratingRepository.save(rating);
    }


}

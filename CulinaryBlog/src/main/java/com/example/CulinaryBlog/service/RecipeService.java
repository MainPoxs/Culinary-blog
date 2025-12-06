package com.example.CulinaryBlog.service;

import com.example.CulinaryBlog.model.Person;
import com.example.CulinaryBlog.model.Recipe;
import com.example.CulinaryBlog.repository.RecipeRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class RecipeService {
    private final RecipeRepository recipeRepository;

    public RecipeService(RecipeRepository recipeRepository) {
        this.recipeRepository = recipeRepository;
    }
    public boolean saveRecipe(Recipe recipe) {
        recipeRepository.save(recipe);
        return true;
    }
    public Recipe findById(Integer recipeId) {
        return recipeRepository.findById(recipeId)
                .orElseThrow(() -> new RuntimeException("Рецепт не найден"));
    }
    public List<Recipe> findAllWithComments(){
        return recipeRepository.findAllWithComments();
    }

    public void deleteRecipe(Recipe recipe){
         recipeRepository.delete(recipe);
    }

    public List<Recipe> findTopRatedRecipes() {
        return recipeRepository.findTopRatedRecipes();
    }
    public List<Object[]> findRecipeAvg() {
        List<Object[]> results = recipeRepository.findRecipeAvg();

        results.sort((a, b) -> {
            Double avgA = (Double) a[1];
            Double avgB = (Double) b[1];
            return Double.compare(avgB, avgA);
        });

        return results;
    }
    public List<Recipe> findRecipesOfDay(int count) {
        if (count <= 0) return List.of();
        return recipeRepository.findRandomRecipes(count);
    }

    public List<Recipe> findByTitle(String title) {
        return recipeRepository.findByTitleContainingIgnoreCase(title);
    }
}

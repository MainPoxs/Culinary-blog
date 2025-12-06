package com.example.CulinaryBlog.controller;

import com.example.CulinaryBlog.model.Comment;
import com.example.CulinaryBlog.model.Person;
import com.example.CulinaryBlog.model.Rating;
import com.example.CulinaryBlog.service.RatingService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.ui.Model;
import com.example.CulinaryBlog.model.Recipe;
import com.example.CulinaryBlog.service.CommentService;
import com.example.CulinaryBlog.service.RecipeService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;

@Controller
public class RecipeController {
    private final RecipeService recipeService;
    private final CommentService commentService;
    private final RatingService ratingService;

    public RecipeController(RecipeService recipeService,
                            CommentService commentService,
                            RatingService ratingService) {
        this.recipeService = recipeService;
        this.commentService = commentService;
        this.ratingService = ratingService;
    }
    @GetMapping("/recipes/list")
    public String listRecipes(@RequestParam(required = false) String search,
                              @AuthenticationPrincipal Person currentUser,
                              Model model) {
        List<Recipe> recipes;
        if (search != null && !search.trim().isEmpty()) {
            recipes = recipeService
                    .findByTitle(search.trim());
        } else {
            recipes = recipeService.findAllWithComments();
        }

        model.addAttribute("currentUser", currentUser);
        model.addAttribute("recipes", recipes);
        model.addAttribute("searchQuery", search); // чтобы поле поиска сохранило значение

        return "recipes/list";
    }

    @PostMapping("/recipes/list/{id}")
    public String addComment(@PathVariable Integer id,
                             @RequestParam String content,
                             @AuthenticationPrincipal Person currentUser,
                             Model model){
        if (currentUser == null) {
            return "redirect:/login";
        }
        Recipe recipe = recipeService.findById(id);
        Comment comment = new Comment();
        comment.setUser(currentUser);
        comment.setRecipe(recipe);
        comment.setContent(content);
        comment.setCreatedAt(Instant.now());
        commentService.saveComment(comment);

        return "redirect:/recipes/list";
    }
    @GetMapping("/recipes/more-desc/{id}")
    public String viewRecipe(@PathVariable Integer id,
                             @AuthenticationPrincipal Person currentUser,
                             Model model) {
        Recipe recipe = recipeService.findById(id);
        model.addAttribute("recipe", recipe);
        model.addAttribute("currentUser", currentUser);
        return "recipes/more-desc";
    }
    @PostMapping("/recipes/list/score/{id}")
    public String rateRecipe(@PathVariable Integer id,
                             @RequestParam Integer score,
                             @AuthenticationPrincipal Person currentUser) {
        if (currentUser == null || score == null || score < 1 || score > 5)
            return "redirect:/recipes/list";

        Recipe recipe = recipeService.findById(id);
        ratingService.saveOrUpdateRating(currentUser, recipe, score);

        return "redirect:/recipes/list";
    }

    @GetMapping("/recipes/top")
    public String getTopRecipe(Model model){
        List<Object[]> topRecipes = recipeService.findRecipeAvg();

        model.addAttribute("topRecipes", topRecipes);

        return "recipes/top";
    }

}


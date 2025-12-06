package com.example.CulinaryBlog.controller;

import com.example.CulinaryBlog.model.Person;
import com.example.CulinaryBlog.repository.RoleRepository;
import com.example.CulinaryBlog.service.BlogService;
import com.example.CulinaryBlog.service.RecipeService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.ui.Model;

@Controller
public class HomeController {

    private final RecipeService recipeService;

    public HomeController(RecipeService recipeService) {
        this.recipeService = recipeService;
    }

    @GetMapping({"/", "/index"})
    public String getIndex(@AuthenticationPrincipal Person currentUser,
                           Model model) {
        if (currentUser != null) {
            model.addAttribute("currentUser", currentUser);
            model.addAttribute("role",
                    currentUser.getRole().getRoleName());
        } else {
            model.addAttribute("currentUser", null);
            model.addAttribute("role", null);
        }
        // Добавляем "Рецепты дня" — минимум 6 рецептов
        model.addAttribute("recipesOfDay",
                recipeService.findRecipesOfDay(6));
        return "index";
    }



}


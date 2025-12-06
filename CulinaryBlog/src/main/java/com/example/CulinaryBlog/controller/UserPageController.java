package com.example.CulinaryBlog.controller;

import com.example.CulinaryBlog.model.Blog;
import com.example.CulinaryBlog.model.Person;
import com.example.CulinaryBlog.model.Recipe;
import com.example.CulinaryBlog.service.BlogService;
import com.example.CulinaryBlog.service.RecipeService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Set;
import java.util.UUID;

@Controller
public class UserPageController {
    private final BlogService blogService;
    private final RecipeService recipeService;

    public UserPageController(BlogService blogService,
                              RecipeService recipeService) {
        this.blogService = blogService;
        this.recipeService = recipeService;
    }

    @GetMapping("/blogpage")
    public String getBlogPage(@AuthenticationPrincipal Person currentUser,
                              Model model) {
        model.addAttribute("currentUser", currentUser);
        // Получаем блог авторизованного пользователя
        Blog blog = blogService.findByAuthor(currentUser);


        if (blog == null) {
            model.addAttribute("blog", null);
        } else if (blog.getBlocked()) {
            model.addAttribute("error",
                    "Ваш блог временно заблокирован.");
            model.addAttribute("blog", blog);
        } else {
            model.addAttribute("blog", blog);
        }
        return "blogpage";
    }

    @GetMapping("/articlepage")
    public String getArticle(){
        return "articlepage";
    }

    @GetMapping("/recipepage")
    public String getRecipepage(Model model) {
        model.addAttribute("recipe", new Recipe());
        return "recipepage";
    }

    @PostMapping("/articlepage")
    public String addBlog(@ModelAttribute Blog blog,
                          @AuthenticationPrincipal Person currentUser) {
        if (currentUser != null) {
            blog.setAuthor(currentUser);
            blog.setBlocked(false);
            blogService.saveBlog(blog);
            return "redirect:/blogpage";
        }
        return "redirect:/articlepage";
    }

    @GetMapping("/edit-blog/{id}")
    public String showEditBlogForm(@PathVariable Integer id,
                                   @AuthenticationPrincipal Person currentUser,
                                   Model model) {
        Blog blog = blogService.findById(id);
        if (!blog.getAuthor().getId().equals(currentUser.getId())) {
            return "redirect:/login";
        }

        model.addAttribute("blog", blog);
        return "edit-blog";
    }

    @PostMapping("/edit-blog")
    public String editBlog(@AuthenticationPrincipal Person currentUser,
                           @RequestParam String title,
                           @RequestParam String description)
    {
        Blog blog = blogService.findByAuthor(currentUser);

        if (blog == null) {
            return "edit-blog";
        }

        blog.setTitle(title);
        blog.setDescription(description);
        blogService.saveBlog(blog);
        return "redirect:/blogpage";
    }
    @PostMapping("/blog-delete")
    public String deleteBlog(@RequestParam Integer blogId,
                             @AuthenticationPrincipal Person currentUser) {
        // 1. Получаем блог из БД
        Blog blog = blogService.findById(blogId);

        // 2. Проверяем, что блог принадлежит текущему пользователю
        if (!blog.getAuthor().getId().equals(currentUser.getId())) {
            return "redirect:/blogpage?error";
        }

        // 3. Удаляем блог и связанные рецепты
        blogService.deleteBlog(blogId);

        return "redirect:/blogpage";
    }

    @GetMapping("/recipe-edit/{id}")
    public String showEditRecipeForm(@PathVariable Integer id,
                                   @AuthenticationPrincipal Person currentUser,
                                   Model model) {
        // Проверка прав
        Recipe recipe = recipeService.findById(id);
        if (!recipe.getBlog().getAuthor().getId().equals(currentUser.getId())) {
            return "redirect:/login";
        }

        model.addAttribute("recipe", recipe);
        return "recipe-edit";
    }

    public static String checkImage(@ModelAttribute Recipe recipe,
                                    @RequestParam(value = "uploadedImage", required = false)
                                    MultipartFile uploadedImage,
                                    @AuthenticationPrincipal Person currentUser,
                                    RedirectAttributes redirectAttributes){

        // Обработка изображения
        if (uploadedImage != null && !uploadedImage.isEmpty()) {
            try {
                // извлекает расширение файла
                String originalFilename = uploadedImage.getOriginalFilename();
                //если расширения нет
                String extension = "";
                //проверяет расширение
                if (originalFilename != null && originalFilename.lastIndexOf('.') > 0) {
                    extension = originalFilename
                            .substring(originalFilename
                                    .lastIndexOf('.')).toLowerCase();
                }

                // Разрешенные форматы изображений
                if (!Set.of(".jpg", ".jpeg", ".png", ".gif", ".webp").contains(extension)) {
                    redirectAttributes.addFlashAttribute("error",
                            "Разрешены только изображения:" +
                                    " JPG, PNG, GIF, WEBP, JPEG");
                    return "redirect:/recipepage";
                }

                // Генерируем уникальное имя файла
                String filename = UUID.randomUUID() + extension;
                Path uploadPath = Paths.get("uploads/recipes/");
                Files.createDirectories(uploadPath);

                // Сохраняем файл
                Path filePath = uploadPath.resolve(filename);
                uploadedImage.transferTo(filePath);
                // Сохраняем путь в сущность
                recipe.setImage("uploads/recipes/" + filename);

            } catch (IOException e) {
                redirectAttributes.addFlashAttribute("error",
                        "Не удалось сохранить изображение: " + e.getMessage());
                return "redirect:/recipepage";
            }
        }
      return null;
    }
    @PostMapping("/recipepage")
    public String createRecipe(
            @ModelAttribute Recipe recipe,
            @RequestParam(value = "uploadedImage", required = false) MultipartFile uploadedImage,
            @AuthenticationPrincipal Person currentUser,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (currentUser == null) {
            return "redirect:/login";
        }

        // Валидация изображения
        String originalFilename = uploadedImage != null ? uploadedImage.getOriginalFilename() : null;
        String extension = "";
        if (originalFilename != null && originalFilename.lastIndexOf('.') > 0) {
            extension = originalFilename.substring(originalFilename.lastIndexOf('.')).toLowerCase();
        }
        checkImage(recipe, uploadedImage, currentUser, redirectAttributes);
        try {
            Blog blog = blogService.findByAuthor(currentUser);
            if (blog == null) {
                model.addAttribute("recipe", recipe);
                model.addAttribute("error", "Блог не найден. Создайте блог.");
                return "recipepage";
            }

            recipe.setAuthor(currentUser);
            recipe.setBlog(blog);
            recipe.setBlocked(false);
            recipeService.saveRecipe(recipe);

            // Только при успехе — редирект
            return "redirect:/blogpage";

        } catch (Exception e) {
            model.addAttribute("recipe", recipe);
            model.addAttribute("error", "Не удалось создать рецепт: " + e.getMessage());
            return "recipepage";
        }
    }

    @PostMapping("/recipe-edit")
    public String updateRecipe(@ModelAttribute Recipe recipe,
                               @RequestParam(value = "uploadedImage", required = false)
                               MultipartFile uploadedImage,
                               @AuthenticationPrincipal Person currentUser,
                               RedirectAttributes redirectAttributes) {
        // 1. Получаем рецепт из БД
        Recipe recipeFromDb = recipeService.findById(recipe.getId());

        // 2. Проверяем права по данным из БД
        if (!recipeFromDb.getBlog().getAuthor().getId().equals(currentUser.getId())) {
            return "redirect:/blogpage?error";
        }

        checkImage(recipe, uploadedImage, currentUser, redirectAttributes);
        // 3. Обновляем данные
        recipeFromDb.setTitle(recipe.getTitle());
        recipeFromDb.setDescription(recipe.getDescription());
        recipeFromDb.setIngredients(recipe.getIngredients());
        recipeFromDb.setInstructions(recipe.getInstructions());

        recipeService.saveRecipe(recipeFromDb);
        return "redirect:/blogpage";
    }

    @PostMapping("/recipe/delete")
    public String deleteRecipe(@RequestParam Integer recipeId,
                               @AuthenticationPrincipal Person currentUser) {
        Recipe recipe = recipeService.findById(recipeId);

        //Проверяем, что рецепт принадлежит текущему пользователю
        if (!recipe.getBlog().getAuthor().getId().equals(currentUser.getId())) {
            return "redirect:/blogpage?error";
        }

        recipeService.deleteRecipe(recipe);

        return "redirect:/blogpage";
    }


}


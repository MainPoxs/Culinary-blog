package com.example.CulinaryBlog.controller;

import com.example.CulinaryBlog.model.Blog;
import com.example.CulinaryBlog.model.Person;
import com.example.CulinaryBlog.model.Recipe;
import com.example.CulinaryBlog.service.AdminService;
import com.example.CulinaryBlog.service.BlogService;
import com.example.CulinaryBlog.service.RecipeService;
import com.example.CulinaryBlog.service.UserService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
public class AdminContentController {
    private final BlogService blogService;
    private final RecipeService recipeService;
    private final UserService userService;
    private final AdminService adminService;

    public AdminContentController(BlogService blogService,
                                  RecipeService recipeService,
                                  UserService userService, AdminService adminService) {
        this.blogService = blogService;
        this.recipeService = recipeService;
        this.userService = userService;
        this.adminService = adminService;
    }

    //Блог
    @GetMapping("/admin/blogs")
    public String listBlogs(@AuthenticationPrincipal Person admin,
                            Model model) {
        model.addAttribute("currentUser", admin);
        List<Blog> blogs = blogService.findAll();
        if(blogs != null)
            model.addAttribute("blogs", blogs);
        else
            model.addAttribute("blogs", null);

        return "admin/blogs";
    }

    @GetMapping("/admin/blogs_add")
    public String addBlogForm(@AuthenticationPrincipal Person admin,
                              @ModelAttribute ("blog") Blog blog,
                              Model model) {
        model.addAttribute("currentUser", admin);
        model.addAttribute("users", userService.findAll());
        return "admin/blogs_add";
    }
    @PostMapping("/admin/blogs_add")
    public String addBlog(@ModelAttribute Blog blog,
                          @RequestParam Integer authorId) {
        Person author = adminService.findById(authorId);

        blog.setAuthor(author);
        blog.setBlocked(false);
        blogService.saveBlog(blog);
        return "redirect:/admin/blogs";
    }
    @GetMapping("/admin/blogs_edit/{id}")
    public String editBlogForm(@PathVariable Integer id,
                               @AuthenticationPrincipal Person admin,
                               Model model) {
        Blog blog = blogService.findById(id);
        if (blog == null)
            return "redirect:/admin/blogs";

        model.addAttribute("currentUser", admin);
        model.addAttribute("blog", blog);
        model.addAttribute("users", userService.findAll());
        return "admin/blogs_edit";
    }

    @PostMapping("/admin/blogs_edit")
    public String updateBlog(@ModelAttribute Blog blog,
                             @RequestParam Integer authorId) {
        Blog b = blogService.findById(blog.getId());
        if (b != null) {
            b.setTitle(blog.getTitle());
            b.setDescription(blog.getDescription());
            b.setAuthor(adminService.findById(authorId));
            blogService.saveBlog(b);
        }
        return "redirect:/admin/blogs";
    }

    @PostMapping("/admin/blogs/delete")
    public String deleteBlog(@RequestParam Integer id) {
        blogService.deleteBlog(id);
        return "redirect:/admin/blogs";
    }
    @GetMapping("/admin/blogs/block/{id}")
    public String blockBlog(@PathVariable Integer id) {
        Blog blog = blogService.findById(id);

        if (blog != null) {
            blog.setBlocked(true);
            blogService.saveBlog(blog);
        }
        return "redirect:/admin/blogs";
    }

    @GetMapping("/admin/blogs/unblock/{id}")
    public String unblockBlog(@PathVariable Integer id) {

        Blog blog = blogService.findById(id);
        if (blog != null) {
            blog.setBlocked(false);
            blogService.saveBlog(blog);
        }
        return "redirect:/admin/blogs";
    }


//Рецепты
    @GetMapping("/admin/recipes")
    public String listRecipes(@AuthenticationPrincipal Person admin,
                              Model model) {
        model.addAttribute("currentUser", admin);
        model.addAttribute("recipes",
                recipeService.findAllWithComments());
        return "admin/recipes";
    }

    @GetMapping("/admin/recipes_add")
    public String addRecipeForm(@AuthenticationPrincipal Person admin,
                                @ModelAttribute ("recipe") Recipe recipe,
                                Model model) {
        model.addAttribute("currentUser", admin);
        model.addAttribute("users", userService.findAll());
        model.addAttribute("blogs", blogService.findAll());
        return "admin/recipes_add";
    }
    @PostMapping("/admin/recipes_add")
    public String addRecipe(@ModelAttribute Recipe recipe,
                            @RequestParam(value = "uploadedImage", required = false)
                            MultipartFile uploadedImage,
                            @AuthenticationPrincipal Person currentUser,
                            @RequestParam Integer blogId,
                            RedirectAttributes redirectAttributes) {
        // Валидация изображения
        String originalFilename = uploadedImage != null ? uploadedImage.getOriginalFilename() : null;
        String extension = "";
        if (originalFilename != null && originalFilename.lastIndexOf('.') > 0) {
            extension = originalFilename.substring(originalFilename.lastIndexOf('.')).toLowerCase();
        }

        UserPageController.checkImage(recipe, uploadedImage, currentUser, redirectAttributes);

        Blog blog = blogService.findById(blogId);

        recipe.setAuthor(blog.getAuthor());
        recipe.setBlog(blog);
        recipe.setBlocked(false);
        recipeService.saveRecipe(recipe);

        return "redirect:/admin/recipes";
    }

    @GetMapping("/admin/recipes_edit/{id}")
    public String editRecipeForm(@PathVariable Integer id,
                                 @AuthenticationPrincipal Person admin,
                                 Model model) {
        Recipe recipe = recipeService.findById(id);
        if (recipe == null)
            return "redirect:/admin/recipes";

        model.addAttribute("currentUser", admin);
        model.addAttribute("recipe", recipe);
        model.addAttribute("users", userService.findAll());
        model.addAttribute("blogs", blogService.findAll());
        return "admin/recipes_edit";
    }

    @PostMapping("/admin/recipes_edit")
    public String updateRecipe(@ModelAttribute Recipe recipe,
                               @RequestParam(value = "uploadedImage", required = false)
                               MultipartFile uploadedImage,
                               @AuthenticationPrincipal Person currentUser,
                               @RequestParam Integer blogId,
                               RedirectAttributes redirectAttributes) {

        Recipe res = recipeService.findById(recipe.getId());
        Blog blog = blogService.findById(blogId);

        UserPageController.checkImage(recipe,
                uploadedImage, currentUser, redirectAttributes);

        if (res != null) {
            res.setTitle(recipe.getTitle());
            res.setDescription(recipe.getDescription());
            res.setIngredients(recipe.getIngredients());
            res.setInstructions(recipe.getInstructions());
            res.setBlog(blog);
            res.setAuthor(blog.getAuthor());
            recipeService.saveRecipe(res);
        }
        return "redirect:/admin/recipes";
    }

    @PostMapping("/admin/recipes/delete")
    public String deleteRecipe(@RequestParam Integer id) {
        Recipe recipe = recipeService.findById(id);
        recipeService.deleteRecipe(recipe);

        return "redirect:/admin/recipes";
    }
    @GetMapping("/admin/recipes/block/{id}")
    public String blockRecipe(@PathVariable Integer id,
                              @AuthenticationPrincipal Person currentUser) {
        Recipe recipe = recipeService.findById(id);

        if (recipe != null) {
            recipe.setBlocked(true);
            recipeService.saveRecipe(recipe);
        }
        return "redirect:/admin/recipes";
    }

    @GetMapping("/admin/recipes/unblock/{id}")
    public String unblockRecipe(@PathVariable Integer id,
                                @AuthenticationPrincipal Person currentUser) {
        Recipe recipe = recipeService.findById(id);
        if (recipe != null) {
            recipe.setBlocked(false);
            recipeService.saveRecipe(recipe);
        }
        return "redirect:/admin/recipes";
    }

}


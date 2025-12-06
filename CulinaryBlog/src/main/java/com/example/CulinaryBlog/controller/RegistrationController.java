package com.example.CulinaryBlog.controller;

import com.example.CulinaryBlog.model.Person;
import com.example.CulinaryBlog.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@Controller
public class RegistrationController {

    private final UserService userService;

    public RegistrationController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/registration")
    public String getIndex(){
        return "registration";
    }

    @PostMapping("/registration")
    public String addUser(@ModelAttribute Person p){
        p.setEnabled(true);
        if(userService.savePerson(p))
            return "redirect:/login";
        return "registration";
    }
}


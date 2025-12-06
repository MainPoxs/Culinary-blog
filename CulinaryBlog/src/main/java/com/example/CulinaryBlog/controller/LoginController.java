package com.example.CulinaryBlog.controller;

import com.example.CulinaryBlog.model.Person;
import com.example.CulinaryBlog.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.time.Period;

@Controller
public class LoginController {

    @GetMapping("/login")
    public String getLogin(){
        return "login";
    }

}


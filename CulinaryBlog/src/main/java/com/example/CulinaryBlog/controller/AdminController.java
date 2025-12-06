package com.example.CulinaryBlog.controller;

import com.example.CulinaryBlog.model.Person;
import com.example.CulinaryBlog.service.AdminService;
import com.example.CulinaryBlog.service.RoleService;
import com.example.CulinaryBlog.service.UserService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class AdminController {
    private final UserService userService;
    private final AdminService adminService;
    private final RoleService roleService;

    public AdminController(UserService userService,
                           AdminService adminService,
                           RoleService roleService) {
        this.userService = userService;
        this.adminService = adminService;
        this.roleService = roleService;
    }
    @GetMapping("/admin/adminpage")
    public String getAdminPage(@AuthenticationPrincipal Person currentUser,
                               Model model){
        model.addAttribute("currentUser", currentUser);
        model.addAttribute("role",
                currentUser.getRole().getRoleName());
        return "admin/adminpage";
    }
    @GetMapping("/admin/users")
    public String getUsersPage(@AuthenticationPrincipal Person currentUser,
                               Model model){
        model.addAttribute("currentUser", currentUser);
        model.addAttribute("role", currentUser.getRole().getRoleName());
        model.addAttribute("users", userService.findAll());
        return "admin/users";
    }

    @GetMapping("/admin/users_add")
    public  String getAddUser(@AuthenticationPrincipal Person currentUser,
                              Model model){
        model.addAttribute("currentUser", currentUser);
        return "admin/users_add";
    }

    @PostMapping("/admin/users_add")
    public String addUserByAdmin(@ModelAttribute Person person,
                                 @RequestParam String roleName,
                                 @RequestParam(required = false) Boolean blocked) {

        // Устанавливаем enabled: если blocked = true → enabled = false
        person.setEnabled(blocked == null || !blocked);

        adminService.savePersonWithRole(person, roleName);
        return "redirect:/admin/users";
    }
    @GetMapping("/admin/users_edit/{id}")
    public String getEditUser(@PathVariable Integer id,
                              @AuthenticationPrincipal Person currentUser,
                              Model model) {
        Person person = adminService.findById(id);
        model.addAttribute("person", person);
        model.addAttribute("currentUser", currentUser);
        model.addAttribute("availableRoles", roleService.findAll());
        return "admin/users_edit";
    }

    @PostMapping("/admin/users_edit")
    public String updateUser(@ModelAttribute("person") Person person) {
        Person p = adminService.findById(person.getId());
        if(p != null) {
            p.setNamePerson(person.getNamePerson());
            p.setEmail(person.getEmail());
            adminService.updatePerson(p);
        }
        return "redirect:/admin/users";
    }
    @PostMapping("/user/delete")
    public String deleteUser(@RequestParam Integer id){
        Person p = adminService.findById(id);
        if(p != null)
            adminService.deleteUser(p);

        return "redirect:/admin/users";
    }
    @GetMapping("/admin/users/block/{id}")
    public String blockUser(@PathVariable Integer id) {
        Person person = adminService.findById(id);
        if (person != null) {
            person.setEnabled(false);
            adminService.updatePerson(person);
        }
        return "redirect:/admin/users";
    }
    @GetMapping("/admin/users/unblock/{id}")
    public String unblockUser(@PathVariable Integer id) {
        Person person = adminService.findById(id);
        if (person != null) {
            person.setEnabled(true);
            adminService.updatePerson(person);
        }
        return "redirect:/admin/users";
    }
}

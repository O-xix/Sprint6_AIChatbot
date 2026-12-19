package com.example.demo.controller;

import java.security.Principal;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.data.domain.Sort;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import com.example.demo.model.AppUser;
import com.example.demo.service.UserService;
import org.springframework.web.bind.annotation.RequestBody;




@Controller
@RequestMapping("/admin")
public class AdminController {
    private final AppUserRepo users;
    private final UserService userService;

    public AdminController(AppUserRepo users, UserService userService) {
        this.users = users;
        this.userService = userService;
    }

    @GetMapping
    public String UserList(Model model) {
        model.addAttribute("users", users.findAll(Sort.by("createdAt")));
        return "admin";
    }

    @PostMapping("/users/{id}/delete")
    public String deleteUser(@PathVariable Long id, Principal principal) {
        AppUser target = users.findById(id).orElseThrow();
        if (!target.getEmail().equals(principal.getName())) {
            userService.deleteAccount(target);
        }
        
        return "redirect:/admin";
    }
    
}

package com.shashank.user_management_system.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.shashank.user_management_system.entity.User;
import com.shashank.user_management_system.service.UserService;

@RestController
public class UserController {

    @Autowired
    private UserService service;

    // ADMIN
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/admin/create")
    public User createUser(@RequestBody User user) {
        return service.createUser(user);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/admin/delete/{id}")
    public String deleteUser(@PathVariable Long id) {
        service.deleteUser(id);
        return "Deleted successfully";
    }

    //  ALL
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','USER')")
    @GetMapping("/user/all")
    public List<User> getAllUsers() {
        return service.getAllUsers();
    }

    //  ADMIN + MANAGER + USER (controlled in service)
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','USER')")
    @PutMapping("/user/update/{id}")
    public User updateUser(@PathVariable Long id, @RequestBody User user) {
        return service.updateUser(id, user);
    }
}
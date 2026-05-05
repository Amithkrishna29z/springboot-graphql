package com.example.graphqldemo.controller;

import java.util.List;

import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import com.example.graphqldemo.dto.UserInput;
import com.example.graphqldemo.model.User;
import com.example.graphqldemo.service.UserService;

@Controller
public class UserController {

    private final UserService service;

    public UserController(UserService service) {
        this.service = service;
    }

    @QueryMapping
    public User getUser(@Argument String id) {
        return service.getUser(id);
    }

    @QueryMapping
    public List<User> getAllUsers() {
        return service.getAllUsers();
    }

    @MutationMapping
    public User createUser(@Argument UserInput input) {
        return service.createUser(input.getName(), input.getEmail());
    }

}

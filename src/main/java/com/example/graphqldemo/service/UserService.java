package com.example.graphqldemo.service;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.example.graphqldemo.model.User;
import com.example.graphqldemo.repository.UserRepository;

@Service
public class UserService {

    private final UserRepository repository;

    public UserService(UserRepository repository) {
        this.repository = repository;
    }

    public User createUser(String name, String email) {
        User user = new User();
        user.setId(UUID.randomUUID().toString());
        user.setName(name);
        user.setEmail(email);
        return repository.save(user);
    }

    public User getUser(String id) {
        return repository.findById(id);
    }

    public List<User> getAllUsers() {
        return repository.findAll();
    }
}

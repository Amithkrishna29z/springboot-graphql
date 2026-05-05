package com.example.graphqldemo.repository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;

import com.example.graphqldemo.model.User;

@Repository
public class UserRepository {

    private final Map<String, User> db = new HashMap<>();

    public User save(User user) {
        db.put(user.getId(), user);
        return user;
    }

    public User findById(String id) {
        return db.get(id);
    }

    public List<User> findAll() {
        return new ArrayList<>(db.values());
    }
}

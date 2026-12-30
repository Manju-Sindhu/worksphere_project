package com.example.worksphere;

import java.util.ArrayList;
import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class AuthController {

    record User(String name, String email, String password, String role) {}

    private final List<User> users = new ArrayList<>();

    @PostMapping("/register")
    public String register(@RequestBody User input) {
        String role = users.isEmpty() ? "ADMIN" : "EMPLOYEE";
        users.add(new User(input.name(), input.email(), input.password(), role));
        return input.name() + " registered as " + role;
    }

    @PostMapping("/login")
    public boolean login(@RequestBody User input) {
        return users.stream().anyMatch(u ->
            u.email().equalsIgnoreCase(input.email()) && u.password().equals(input.password()));
    }
}
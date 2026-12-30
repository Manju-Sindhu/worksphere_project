package com.example.worksphere;

import jakarta.servlet.http.HttpSession;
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
    public boolean login(@RequestBody User input, HttpSession session) {
        for (User u : users) {
            if (u.email().equalsIgnoreCase(input.email()) && u.password().equals(input.password())) {
                session.setAttribute("user", u.name() + " (" + u.role() + ")");   // yaad rakho
                return true;
            }
        }
        return false;
    }

    @GetMapping("/me")
    public String me(HttpSession session) {
        Object user = session.getAttribute("user");
        return user == null ? "" : user.toString();   // khali = login nahi
    }

    @PostMapping("/logout")
    public void logout(HttpSession session) {
        session.invalidate();   // session khatam
    }
}
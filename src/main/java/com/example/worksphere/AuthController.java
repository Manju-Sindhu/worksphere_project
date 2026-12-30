package com.example.worksphere;

import com.example.worksphere.Store.User;
import jakarta.servlet.http.HttpSession;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

// Login, register aur users
@RestController
@RequestMapping("/api")
public class AuthController {

    record Input(String name, String email, String password, String role) {}
    record View(long id, String name, String email, String role) {}

    private final Store store;

    public AuthController(Store store) {
        this.store = store;
    }

    private static View view(User u) {
        return new View(u.id(), u.name(), u.email(), u.role());
    }

    private static boolean blank(String s) {
        return s == null || s.isBlank();
    }

    private synchronized User create(Input in, String role) {
        if (blank(in.name()) || blank(in.email()) || blank(in.password())) {
            throw Store.error(HttpStatus.BAD_REQUEST, "Name, email aur password zaroori hai");
        }
        if (store.users.stream().anyMatch(u -> u.email().equalsIgnoreCase(in.email()))) {
            throw Store.error(HttpStatus.CONFLICT, "Ye email pehle se hai");
        }
        User user = new User(store.nextId(), in.name(), in.email(), in.password(), role);
        store.users.add(user);
        return user;
    }

    @PostMapping("/register")
    public String register(@RequestBody Input in) {
        create(in, "EMPLOYEE");
        return in.name() + " registered as EMPLOYEE";
    }

    @PostMapping("/login")
    public boolean login(@RequestBody Input in, HttpSession session) {
        for (User u : store.users) {
            if (u.email().equalsIgnoreCase(in.email()) && u.password().equals(in.password())) {
                session.setAttribute("userId", u.id());
                return true;
            }
        }
        return false;
    }

    @PostMapping("/logout")
    public void logout(HttpSession session) {
        session.invalidate();
    }

    @GetMapping("/me")
    public View me(HttpSession session) {
        return view(store.require(session));
    }

    @GetMapping("/users")
    public List<View> users(HttpSession session) {
        store.require(session, "ADMIN", "MANAGER");
        return store.users.stream().map(AuthController::view).toList();
    }

    @PostMapping("/users")
    public View addUser(@RequestBody Input in, HttpSession session) {
        store.require(session, "ADMIN");
        return view(create(in, checkRole(in.role())));
    }

    // Naam aur role badalna
    @PutMapping("/users/{id}")
    public void editUser(@PathVariable("id") long id, @RequestBody Input in, HttpSession session) {
        User me = store.require(session, "ADMIN");
        store.users.replaceAll(u -> u.id() != id ? u : new User(u.id(),
                blank(in.name()) ? u.name() : in.name(), u.email(), u.password(),
                id == me.id() || blank(in.role()) ? u.role() : checkRole(in.role())));
    }

    @DeleteMapping("/users/{id}")
    public void deleteUser(@PathVariable("id") long id, HttpSession session) {
        User me = store.require(session, "ADMIN");
        if (id == me.id()) {
            throw Store.error(HttpStatus.BAD_REQUEST, "Khud ko delete nahi kar sakte");
        }
        if (store.projects.stream().anyMatch(p -> p.managerId() == id)
                || store.tasks.stream().anyMatch(t -> t.assigneeId() == id)) {
            throw Store.error(HttpStatus.CONFLICT, "Is user ke paas project ya task hai");
        }
        store.users.removeIf(u -> u.id() == id);
    }

    private static String checkRole(String role) {
        if (role == null || !List.of("ADMIN", "MANAGER", "EMPLOYEE").contains(role)) {
            throw Store.error(HttpStatus.BAD_REQUEST, "Role galat hai");
        }
        return role;
    }
}

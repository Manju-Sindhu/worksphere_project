package com.example.worksphere;

import jakarta.servlet.http.HttpSession;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

// Saara data yahan rehta hai (abhi memory me, database baad me)
@Component
public class Store {

    record User(long id, String name, String email, String password, String role) {}
    record Project(long id, String name, long managerId) {}
    record Task(long id, String title, long projectId, long assigneeId,
                String priority, String deadline, String status) {}

    final List<User> users = new CopyOnWriteArrayList<>(List.of(
            new User(1, "Admin", "admin@test.com", "test12345", "ADMIN"),
            new User(2, "Manager", "manager@test.com", "test12345", "MANAGER"),
            new User(3, "Employee", "employee@test.com", "test12345", "EMPLOYEE")));

    final List<Project> projects = new CopyOnWriteArrayList<>(List.of(
            new Project(1, "Website Development", 2),
            new Project(2, "Mobile Application", 2)));

    final List<Task> tasks = new CopyOnWriteArrayList<>(List.of(
            new Task(1, "Design login page", 1, 3, "High", "", "DONE"),
            new Task(2, "Task API", 1, 3, "Medium", "", "IN_PROGRESS"),
            new Task(3, "Write API docs", 2, 3, "Low", "", "TODO")));

    private long lastId = 100;

    synchronized long nextId() {
        return ++lastId;
    }

    static ResponseStatusException error(HttpStatus status, String message) {
        return new ResponseStatusException(status, message);
    }

    // Login wala user nikalta hai; role check bhi karta hai
    User require(HttpSession session, String... roles) {
        Object id = session.getAttribute("userId");
        User me = users.stream().filter(u -> Long.valueOf(u.id()).equals(id)).findFirst()
                .orElseThrow(() -> error(HttpStatus.UNAUTHORIZED, "Pehle login karo"));
        if (roles.length > 0 && !List.of(roles).contains(me.role())) {
            throw error(HttpStatus.FORBIDDEN, "Aapko iski permission nahi hai");
        }
        return me;
    }

    Project project(long id) {
        return projects.stream().filter(p -> p.id() == id).findFirst()
                .orElseThrow(() -> error(HttpStatus.NOT_FOUND, "Project nahi mila"));
    }

    // Admin sab, Manager apne, Employee wo jisme uska task hai
    boolean canSee(User me, Project p) {
        return me.role().equals("ADMIN") || p.managerId() == me.id()
                || tasks.stream().anyMatch(t -> t.projectId() == p.id() && t.assigneeId() == me.id());
    }

    List<Task> tasksFor(User me) {
        return tasks.stream().filter(t -> me.role().equals("ADMIN")
                || (me.role().equals("MANAGER") && project(t.projectId()).managerId() == me.id())
                || t.assigneeId() == me.id()).toList();
    }
}

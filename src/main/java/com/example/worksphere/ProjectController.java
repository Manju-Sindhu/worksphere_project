package com.example.worksphere;

import java.util.ArrayList;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/projects")
public class ProjectController {

    record Project(long id, String name, String manager, int team, int progress, String status) {}

    private final List<Project> projects = new ArrayList<>(List.of(
            new Project(1, "Website Development", "Rahul", 5, 75, "In Progress"),
            new Project(2, "Mobile Application", "Amit", 4, 65, "In Progress"),
            new Project(3, "CRM System", "Priya", 6, 30, "On Hold"),
            new Project(4, "E-Commerce Platform", "Rohit", 3, 30, "Not Started"),
            new Project(5, "HR Management System", "Sneha", 4, 90, "In Progress"),
            new Project(6, "Product Management Tool", "Karan", 5, 50, "In Progress"),
            new Project(7, "Digital Marketing Platform", "Neha", 3, 10, "Not Started"),
            new Project(8, "Inventory Management", "Vikram", 4, 80, "In Progress")));

    private long nextId = 9;

    @GetMapping
    public synchronized List<Project> getAll() {
        return List.copyOf(projects);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public synchronized Project add(@RequestBody Project input) {
        if (input.name() == null || input.name().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Project name zaroori hai");
        }
        Project project = new Project(nextId++, input.name().trim(), "-", 0, 0, "Not Started");
        projects.add(project);
        return project;
    }

    @DeleteMapping("/{id}")
    public synchronized void delete(@PathVariable("id") long id) {
        projects.removeIf(p -> p.id() == id);
    }
}
package com.example.worksphere;

import java.util.ArrayList;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    record Task(String title, String status) {}

    private final List<Task> tasks = new ArrayList<>();

    @GetMapping
    public List<Task> getAll() {
        return tasks;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Task add(@RequestBody Task task) {
        tasks.add(task);
        return task;
    }
}
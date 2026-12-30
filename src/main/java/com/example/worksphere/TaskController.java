package com.example.worksphere;

import com.example.worksphere.Store.Task;
import com.example.worksphere.Store.User;
import jakarta.servlet.http.HttpSession;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    record Input(String title, Long projectId, Long assigneeId,
                 String priority, String deadline, String status) {}

    private final Store store;

    public TaskController(Store store) {
        this.store = store;
    }

    @GetMapping
    public List<Task> getAll(HttpSession session) {
        return store.tasksFor(store.require(session));
    }

    // Manager ya Admin employee ko task dete hain
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Task add(@RequestBody Input in, HttpSession session) {
        User me = store.require(session, "ADMIN", "MANAGER");
        if (in.title() == null || in.title().isBlank() || in.projectId() == null || in.assigneeId() == null) {
            throw Store.error(HttpStatus.BAD_REQUEST, "title, projectId aur assigneeId zaroori hai");
        }
        checkOwner(me, store.project(in.projectId()).managerId());
        if (store.users.stream().noneMatch(u -> u.id() == in.assigneeId() && u.role().equals("EMPLOYEE"))) {
            throw Store.error(HttpStatus.BAD_REQUEST, "Task sirf employee ko de sakte hain");
        }
        Task task = new Task(store.nextId(), in.title(), in.projectId(), in.assigneeId(),
                in.priority() == null ? "Medium" : in.priority(),
                in.deadline() == null ? "" : in.deadline(), "TODO");
        store.tasks.add(task);
        return task;
    }

    @PutMapping("/{id}")
    public void changeStatus(@PathVariable("id") long id, @RequestBody Input in, HttpSession session) {
        User me = store.require(session);
        if (in.status() == null || !List.of("TODO", "IN_PROGRESS", "DONE").contains(in.status())) {
            throw Store.error(HttpStatus.BAD_REQUEST, "Status galat hai");
        }
        Task old = find(id);
        if (old.assigneeId() != me.id()) {
            checkOwner(me, store.project(old.projectId()).managerId());
        }
        store.tasks.replaceAll(t -> t.id() != id ? t : new Task(t.id(), t.title(), t.projectId(),
                t.assigneeId(), t.priority(), t.deadline(), in.status()));
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable("id") long id, HttpSession session) {
        User me = store.require(session, "ADMIN", "MANAGER");
        checkOwner(me, store.project(find(id).projectId()).managerId());
        store.tasks.removeIf(t -> t.id() == id);
    }

    private Task find(long id) {
        return store.tasks.stream().filter(t -> t.id() == id).findFirst()
                .orElseThrow(() -> Store.error(HttpStatus.NOT_FOUND, "Task nahi mila"));
    }

    private void checkOwner(User me, long managerId) {
        if (!me.role().equals("ADMIN") && !(me.role().equals("MANAGER") && me.id() == managerId)) {
            throw Store.error(HttpStatus.FORBIDDEN, "Aapko iski permission nahi hai");
        }
    }
}

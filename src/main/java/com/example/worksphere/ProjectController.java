package com.example.worksphere;

import com.example.worksphere.Store.Project;
import com.example.worksphere.Store.Task;
import com.example.worksphere.Store.User;
import jakarta.servlet.http.HttpSession;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

// Projects aur reports
@RestController
@RequestMapping("/api")
public class ProjectController {

    record Input(String name, Long managerId) {}
    record View(long id, String name, String manager, long team, long progress, String status) {}
    record Report(String name, long total, long pending, long done) {}

    private final Store store;

    public ProjectController(Store store) {
        this.store = store;
    }

    private View view(Project p) {
        List<Task> list = store.tasks.stream().filter(t -> t.projectId() == p.id()).toList();
        long done = list.stream().filter(t -> t.status().equals("DONE")).count();
        long team = list.stream().map(Task::assigneeId).distinct().count();
        long progress = list.isEmpty() ? 0 : done * 100 / list.size();
        String status = list.isEmpty() ? "Not Started" : done == list.size() ? "Completed" : "In Progress";
        String manager = store.users.stream().filter(u -> u.id() == p.managerId())
                .map(User::name).findFirst().orElse("-");
        return new View(p.id(), p.name(), manager, team, progress, status);
    }

    @GetMapping("/projects")
    public List<View> getAll(HttpSession session) {
        User me = store.require(session);
        return store.projects.stream().filter(p -> store.canSee(me, p)).map(this::view).toList();
    }

    @PostMapping("/projects")
    public View add(@RequestBody Input in, HttpSession session) {
        User me = store.require(session, "ADMIN", "MANAGER");
        if (in.name() == null || in.name().isBlank()) {
            throw Store.error(HttpStatus.BAD_REQUEST, "Project ka naam zaroori hai");
        }
        long managerId = me.role().equals("MANAGER") || in.managerId() == null ? me.id() : in.managerId();
        Project project = new Project(store.nextId(), in.name(), managerId);
        store.projects.add(project);
        return view(project);
    }

    @DeleteMapping("/projects/{id}")
    public void delete(@PathVariable("id") long id, HttpSession session) {
        User me = store.require(session, "ADMIN", "MANAGER");
        if (me.role().equals("MANAGER") && store.project(id).managerId() != me.id()) {
            throw Store.error(HttpStatus.FORBIDDEN, "Ye aapka project nahi hai");
        }
        store.tasks.removeIf(t -> t.projectId() == id);
        store.projects.removeIf(p -> p.id() == id);
    }

    // Har employee ke kitne task hain
    @GetMapping("/reports")
    public List<Report> reports(HttpSession session) {
        User me = store.require(session, "ADMIN", "MANAGER");
        List<Task> visible = store.tasksFor(me);
        return store.users.stream().filter(u -> u.role().equals("EMPLOYEE")).map(u -> {
            long total = visible.stream().filter(t -> t.assigneeId() == u.id()).count();
            long done = visible.stream()
                    .filter(t -> t.assigneeId() == u.id() && t.status().equals("DONE")).count();
            return new Report(u.name(), total, total - done, done);
        }).toList();
    }
}

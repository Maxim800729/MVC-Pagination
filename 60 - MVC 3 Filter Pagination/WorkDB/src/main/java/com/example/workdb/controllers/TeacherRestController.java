package com.example.workdb.controllers;

import com.example.workdb.dtos.PageResponse;
import com.example.workdb.entities.Teacher;
import com.example.workdb.repositories.TeacherRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Stream;

@RestController
@RequestMapping("/api/teachers")
public class TeacherRestController {

    private final TeacherRepository repo;

    public TeacherRestController(TeacherRepository repo) {
        this.repo = repo;
    }

    // PAGE + сортировка + поиск
    @GetMapping
    public PageResponse<Teacher> list(
            @RequestParam(defaultValue = "1")  int page,   // 1..N
            @RequestParam(defaultValue = "30") int size,
            @RequestParam(defaultValue = "id") String sort,
            @RequestParam(defaultValue = "asc") String dir,
            @RequestParam(required = false)    String q,
            @RequestParam(defaultValue = "all") String field
    ) {
        page = Math.max(1, page);
        size = Math.max(1, size);

        Sort.Direction direction = "desc".equalsIgnoreCase(dir)
                ? Sort.Direction.DESC : Sort.Direction.ASC;
        var pageable = PageRequest.of(page - 1, size, Sort.by(direction, sort));

        var spec = com.example.workdb.utils.TeacherSpecs.filter(field, q);
        var p = (spec == null) ? repo.findAll(pageable) : repo.findAll(spec, pageable);

        return new PageResponse<>(
                p.getContent(),
                p.getNumber() + 1,
                p.getSize(),
                p.getTotalElements(),
                p.getTotalPages()
        );
    }

    // Полный список (если нужен) — отдельный путь
    @GetMapping("/all")
    public List<Teacher> all(@RequestParam(defaultValue = "id") String sort,
                             @RequestParam(defaultValue = "asc") String dir) {
        var allowed = Set.of("id", "firstName", "lastName", "email", "age");
        String prop = allowed.contains(sort) ? sort : "id";
        Sort.Direction direction = "desc".equalsIgnoreCase(dir)
                ? Sort.Direction.DESC : Sort.Direction.ASC;
        return repo.findAll(Sort.by(direction, prop));
    }

    // READ ONE
    @GetMapping("/{id}")
    public ResponseEntity<Teacher> one(@PathVariable Long id) {
        return repo.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // CREATE
    @PostMapping
    public ResponseEntity<Teacher> create(@RequestBody Teacher t) {
        var saved = repo.save(t);
        return ResponseEntity
                .created(URI.create("/api/teachers/" + saved.getId()))
                .body(saved);
    }

    // SEED (Add All) — создаёт N случайных
    @PostMapping("/seed")
    public List<Teacher> seed(@RequestParam(defaultValue = "10") int size) {
        String[] names = {"John","Jane","Mike","Anna","Sara","Tom","Alex","Kate","Nick","Olga"};
        String[] surn  = {"Smith","Brown","Miller","Davis","Wilson","Taylor","Moore","Clark","Hall","Young"};
        ThreadLocalRandom rnd = ThreadLocalRandom.current();

        List<Teacher> list = Stream.generate(() -> {
            String first = names[rnd.nextInt(names.length)];
            String last  = surn[rnd.nextInt(surn.length)];
            String email = (first + "." + last + rnd.nextInt(100, 1000) + "@example.com").toLowerCase();
            int age      = rnd.nextInt(20, 61); // 20..60
            return new Teacher(first, last, email, age);
        }).limit(size).toList(); // на JDK < 16 → .collect(Collectors.toList())

        return repo.saveAll(list);
    }

    // UPDATE
    @PutMapping("/{id}")
    public ResponseEntity<Teacher> update(@PathVariable Long id, @RequestBody Teacher patch) {
        return repo.findById(id).map(t -> {
            t.setFirstName(Objects.requireNonNullElse(patch.getFirstName(), t.getFirstName()));
            t.setLastName (Objects.requireNonNullElse(patch.getLastName(),  t.getLastName()));
            t.setEmail    (Objects.requireNonNullElse(patch.getEmail(),     t.getEmail()));
            t.setAge      (Objects.requireNonNullElse(patch.getAge(),       t.getAge()));
            return ResponseEntity.ok(repo.save(t));
        }).orElse(ResponseEntity.notFound().build());
    }

    // DELETE ONE
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!repo.existsById(id)) return ResponseEntity.notFound().build();
        repo.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    // CLEAR ALL
    @DeleteMapping
    public ResponseEntity<Void> clear() {
        repo.deleteAll();
        return ResponseEntity.noContent().build();
    }
}

// com.example.workdb.utils/TeacherSpecs.java
package com.example.workdb.utils;

import com.example.workdb.entities.Teacher;
import org.springframework.data.jpa.domain.Specification;

public final class TeacherSpecs {
    private TeacherSpecs() {}

    public static Specification<Teacher> filter(String field, String q) {
        if (q == null || q.isBlank()) return null;
        String s = q.trim().toLowerCase();

        return switch (field == null ? "all" : field.toLowerCase()) {
            case "id"    -> (r, qy, cb) -> cb.equal(r.get("id"), parseLongSafe(s));
            case "name"  -> (r, qy, cb) -> cb.like(cb.lower(r.get("firstName")), "%" + s + "%");
            case "surname" -> (r, qy, cb) -> cb.like(cb.lower(r.get("lastName")), "%" + s + "%");
            case "email" -> (r, qy, cb) -> cb.like(cb.lower(r.get("email")), "%" + s + "%");
            case "age"   -> (r, qy, cb) -> cb.equal(r.get("age"), parseIntSafe(s));
            default -> (r, qy, cb) -> cb.or(
                    cb.like(cb.lower(r.get("firstName")), "%" + s + "%"),
                    cb.like(cb.lower(r.get("lastName")),  "%" + s + "%"),
                    cb.like(cb.lower(r.get("email")),     "%" + s + "%")
            );
        };
    }

    private static Long parseLongSafe(String s) {
        try { return Long.valueOf(s); } catch (Exception e) { return -1L; }
    }
    private static Integer parseIntSafe(String s) {
        try { return Integer.valueOf(s); } catch (Exception e) { return -1; }
    }
}

package com.example.workdb.dtos;

import java.util.List;

public record PageResponse<T>(
        List<T> content,
        int page,          // 1-based
        int size,
        long totalElements,
        int totalPages
) {}

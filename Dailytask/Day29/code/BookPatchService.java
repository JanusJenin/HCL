package com.janus.day29;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

record Book(Long id, String title, String author, double price) {}

@RestController
@RequestMapping("/api/v1/books")
class BookPatchService {
    private final Map<Long, Book> books = new ConcurrentHashMap<>();

    @PatchMapping("/{id}")
    ResponseEntity<Book> patchBook(@PathVariable Long id,
                                   @RequestBody BookPatchRequest patch) {
        Book old = books.get(id);
        if (old == null) return ResponseEntity.notFound().build();

        Book updated = new Book(
                id,
                patch.title() == null ? old.title() : patch.title(),
                patch.author() == null ? old.author() : patch.author(),
                patch.price() == null ? old.price() : patch.price().doubleValue());
        books.put(id, updated);
        return ResponseEntity.ok(updated);
    }
}

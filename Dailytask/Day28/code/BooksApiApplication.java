package com.janus.day28;

import java.net.URI;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@SpringBootApplication
public class BooksApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(BooksApiApplication.class, args);
    }
}

record BookRequest(String title, String author, double price) {
}

record BookResponse(Long id, String title, String author, double price) {
}

@RestController
@RequestMapping("/api/v1/books")
class BookController {

    private final Map<Long, BookResponse> books = new ConcurrentHashMap<>();
    private final AtomicLong nextId = new AtomicLong(1);

    @GetMapping
    List<BookResponse> getBooks(@RequestParam(required = false) String title) {
        return books.values().stream()
                .filter(book -> title == null
                        || book.title().toLowerCase().contains(title.toLowerCase()))
                .sorted(Comparator.comparing(BookResponse::id))
                .toList();
    }

    @GetMapping("/{id}")
    ResponseEntity<BookResponse> getBook(@PathVariable Long id) {
        BookResponse book = books.get(id);
        return book == null ? ResponseEntity.notFound().build()
                : ResponseEntity.ok(book);
    }

    @PostMapping
    ResponseEntity<BookResponse> createBook(@RequestBody BookRequest request) {
        long id = nextId.getAndIncrement();
        BookResponse book = new BookResponse(
                id, request.title(), request.author(), request.price());
        books.put(id, book);

        URI location = URI.create("/api/v1/books/" + id);
        return ResponseEntity.created(location).body(book);
    }

    @PutMapping("/{id}")
    ResponseEntity<BookResponse> updateBook(
            @PathVariable Long id,
            @RequestBody BookRequest request) {
        if (!books.containsKey(id)) {
            return ResponseEntity.notFound().build();
        }

        BookResponse updated = new BookResponse(
                id, request.title(), request.author(), request.price());
        books.put(id, updated);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    ResponseEntity<Void> deleteBook(@PathVariable Long id) {
        if (books.remove(id) == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.noContent().build();
    }
}

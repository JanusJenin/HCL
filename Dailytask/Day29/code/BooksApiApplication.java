package com.janus.day29;

import java.net.URI;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@SpringBootApplication
public class BooksApiApplication {
    public static void main(String[] args) { SpringApplication.run(BooksApiApplication.class, args); }
}
record Book(Long id, String title, String author, double price) {}
record BookRequest(String title, String author, double price) {}
record BookPatch(String title, String author, Double price) {}

@RestController
@RequestMapping("/api/v1")
class BookController {
    private final Map<Long, Book> books = new ConcurrentHashMap<>();
    private final AtomicLong ids = new AtomicLong(1);

    @GetMapping(value="/books", produces={MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    List<Book> all() { return books.values().stream().toList(); }

    @GetMapping(value="/books/{id}", produces={MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    ResponseEntity<Book> one(@PathVariable Long id){
        Book book=books.get(id);
        return book==null?ResponseEntity.notFound().build():ResponseEntity.ok(book);
    }

    @PostMapping(value="/books", produces={MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    ResponseEntity<Book> create(@RequestBody BookRequest request) {
        long id = ids.getAndIncrement();
        Book book = new Book(id, request.title(), request.author(), request.price());
        books.put(id, book);
        return ResponseEntity.created(URI.create("/api/v1/books/" + id)).body(book);
    }

    @PutMapping(value="/books/{id}", produces={MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    ResponseEntity<Book> replace(@PathVariable Long id,@RequestBody BookRequest request){
        if(!books.containsKey(id))return ResponseEntity.notFound().build();
        Book updated=new Book(id,request.title(),request.author(),request.price());
        books.put(id,updated);return ResponseEntity.ok(updated);
    }

    @PatchMapping(value="/books/{id}", produces={MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    ResponseEntity<Book> patch(@PathVariable Long id, @RequestBody BookPatch patch) {
        Book old = books.get(id);
        if (old == null) return ResponseEntity.notFound().build();
        Book updated = new Book(id,
                patch.title() == null ? old.title() : patch.title(),
                patch.author() == null ? old.author() : patch.author(),
                patch.price() == null ? old.price() : patch.price());
        books.put(id, updated);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/books/{id}")
    ResponseEntity<Void> delete(@PathVariable Long id){
        return books.remove(id)==null?ResponseEntity.notFound().build():ResponseEntity.noContent().build();
    }

    @GetMapping(value="/authors/{authorId}/books", produces={MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    List<Book> byAuthor(@PathVariable String authorId) {
        return books.values().stream().filter(b -> b.author().equalsIgnoreCase(authorId)).toList();
    }
}
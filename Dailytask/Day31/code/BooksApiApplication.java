package com.janus.day31;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;

@SpringBootApplication
public class BooksApiApplication {
    public static void main(String[] args) { SpringApplication.run(BooksApiApplication.class,args); }
}
record BookRequest(String title,String author,double price) {}
record Book(Long id,String title,String author,double price) {}

@RestController @RequestMapping("/api/v1/books") @Tag(name="Books")
class BookController {
    private final List<Book> books=new CopyOnWriteArrayList<>();
    private final AtomicLong ids=new AtomicLong(1);

    @GetMapping @Operation(summary="List all books")
    @ApiResponse(responseCode="200",description="Books returned")
    List<Book> all(){ return books; }

    @PostMapping @Operation(summary="Create a book")
    @ApiResponse(responseCode="201",description="Book created")
    @ApiResponse(responseCode="400",description="Invalid request")
    ResponseEntity<Book> create(@RequestBody BookRequest request){
        Book book=new Book(ids.getAndIncrement(),request.title(),request.author(),request.price());
        books.add(book);
        return ResponseEntity.created(java.net.URI.create("/api/v1/books/"+book.id())).body(book);
    }
}
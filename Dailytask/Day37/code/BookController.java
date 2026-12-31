package com.janus.day37;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/v1/books")
class BookController {
    @GetMapping
    List<String> all(){return List.of("Java Basics","Spring Boot","SQL Fundamentals");}

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    String create(){return "Book created by admin";}

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    String delete(@PathVariable Long id){
        if(id<1)throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Book not found");
        return "Book deleted by admin";
    }
}
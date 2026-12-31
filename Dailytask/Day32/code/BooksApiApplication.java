package com.janus.day32;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import jakarta.persistence.*;

@SpringBootApplication
public class BooksApiApplication {
    public static void main(String[] args){ SpringApplication.run(BooksApiApplication.class,args); }
}
@Entity @Table(name="books")
class Book {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(nullable=false) private String title;
    @Column(nullable=false) private String author;
    private double price;
    protected Book(){}
    Book(String title,String author,double price){this.title=title;this.author=author;this.price=price;}
    public Long getId(){return id;} public String getTitle(){return title;}
    public String getAuthor(){return author;} public double getPrice(){return price;}
    public void setTitle(String title){this.title=title;} public void setAuthor(String author){this.author=author;} public void setPrice(double price){this.price=price;}
}
interface BookRepository extends JpaRepository<Book,Long> {
    List<Book> findByAuthorContainingIgnoreCase(String author);
    @Query("select b from Book b where b.price < :maxPrice")
    List<Book> findAffordable(@org.springframework.data.repository.query.Param("maxPrice") double maxPrice);
}
@RestController @RequestMapping("/api/v1/books")
class BookController {
    private final BookRepository repository;
    BookController(BookRepository repository){this.repository=repository;}
    @GetMapping List<Book> all(){return repository.findAll();}
    @GetMapping("/{id}") org.springframework.http.ResponseEntity<Book> one(@PathVariable Long id){
        return repository.findById(id).map(org.springframework.http.ResponseEntity::ok)
                .orElseGet(()->org.springframework.http.ResponseEntity.notFound().build());
    }
    @GetMapping("/search") List<Book> byAuthor(@RequestParam String author){
        return repository.findByAuthorContainingIgnoreCase(author);
    }
    @PostMapping org.springframework.http.ResponseEntity<Book> create(@RequestBody BookRequest request){
        Book saved=repository.save(new Book(request.title(),request.author(),request.price()));
        return org.springframework.http.ResponseEntity.created(java.net.URI.create("/api/v1/books/"+saved.getId())).body(saved);
    }
    @PutMapping("/{id}") org.springframework.http.ResponseEntity<Book> update(@PathVariable Long id,@RequestBody BookRequest request){
        return repository.findById(id).map(old->{
            old.setTitle(request.title());old.setAuthor(request.author());old.setPrice(request.price());
            Book updated=repository.save(old);
            return org.springframework.http.ResponseEntity.ok(updated);
        }).orElseGet(()->org.springframework.http.ResponseEntity.notFound().build());
    }
    @DeleteMapping("/{id}") org.springframework.http.ResponseEntity<Void> delete(@PathVariable Long id){
        if(!repository.existsById(id))return org.springframework.http.ResponseEntity.notFound().build();
        repository.deleteById(id);return org.springframework.http.ResponseEntity.noContent().build();
    }
}
record BookRequest(String title,String author,double price) {}
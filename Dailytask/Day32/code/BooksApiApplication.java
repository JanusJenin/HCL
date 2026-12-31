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
    @GetMapping("/search") List<Book> byAuthor(@RequestParam String author){
        return repository.findByAuthorContainingIgnoreCase(author);
    }
    @PostMapping Book create(@RequestBody BookRequest request){
        return repository.save(new Book(request.title(),request.author(),request.price()));
    }
}
record BookRequest(String title,String author,double price) {}
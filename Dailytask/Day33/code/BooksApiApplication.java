package com.janus.day33;

import java.util.List;
import java.util.Map;
import java.util.ArrayList;
import com.fasterxml.jackson.annotation.JsonIgnore;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.http.ResponseEntity;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import jakarta.persistence.*;

@SpringBootApplication
public class BooksApiApplication {
    public static void main(String[] args){SpringApplication.run(BooksApiApplication.class,args);}
}
@Entity @Table(name="authors")
class Author {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(nullable=false) private String name;
    @OneToMany(mappedBy="author") @JsonIgnore private List<Book> books = new ArrayList<>();
    protected Author(){}
    Author(String name){this.name=name;}
    public Long getId(){return id;} public String getName(){return name;}
}
@Entity @Table(name="books")
class Book {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(nullable=false) private String title;
    private double price;
    private boolean borrowed;
    @Version private long version;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="author_id",nullable=false) private Author author;
    protected Book(){}
    Book(String title,double price,Author author){this.title=title;this.price=price;this.author=author;}
    public Long getId(){return id;} public String getTitle(){return title;}
    public double getPrice(){return price;} public Author getAuthor(){return author;}
    public boolean isBorrowed(){return borrowed;} public void setBorrowed(boolean borrowed){this.borrowed=borrowed;}
}
interface AuthorRepository extends JpaRepository<Author,Long>{}
interface BookRepository extends JpaRepository<Book,Long>{
    @EntityGraph(attributePaths="author")
    Page<Book> findAll(Pageable pageable);
    @EntityGraph(attributePaths="author")
    Page<Book> findByAuthor_Id(Long authorId, Pageable pageable);
    @Query("select b from Book b join fetch b.author where b.id=:id")
    Book findWithAuthor(@Param("id") Long id);
}
@Service
class BorrowService {
    private final BookRepository books;
    BorrowService(BookRepository books){this.books=books;}
    @Transactional
    public void borrow(Long id, boolean forceFailure){
        Book book=books.findById(id).orElseThrow();
        if(book.isBorrowed()) throw new IllegalStateException("Book is already borrowed");
        book.setBorrowed(true);
        books.save(book);
        if(forceFailure) throw new IllegalStateException("Forced failure to demonstrate rollback");
    }
}
record NewBookRequest(String title,double price,Long authorId) {}
@RestController @RequestMapping("/api/v1/authors")
class AuthorController {
    private final AuthorRepository authors;
    AuthorController(AuthorRepository authors){this.authors=authors;}
    @PostMapping Author create(@RequestBody Map<String,String> body){return authors.save(new Author(body.get("name")));}
}
@RestController @RequestMapping("/api/v1/authors/{authorId}/books")
class AuthorBooksController {
    private final BookRepository books;
    AuthorBooksController(BookRepository books){this.books=books;}
    @GetMapping Page<Book> byAuthor(@PathVariable Long authorId, Pageable pageable){return books.findByAuthor_Id(authorId,pageable);}
}
@RestController @RequestMapping("/api/v1/books")
class BookController {
    private final BookRepository books;
    private final AuthorRepository authors;
    private final BorrowService borrowService;
    BookController(BookRepository books, AuthorRepository authors, BorrowService borrowService){this.books=books;this.authors=authors;this.borrowService=borrowService;}
    @GetMapping Page<Book> all(Pageable pageable){return books.findAll(pageable);}
    @PostMapping Book create(@RequestBody NewBookRequest request){
        Author author=authors.findById(request.authorId()).orElseThrow();
        return books.save(new Book(request.title(),request.price(),author));
    }
    @GetMapping("/{id}") Book one(@PathVariable Long id){return books.findWithAuthor(id);}
    @PostMapping("/{id}/borrow") ResponseEntity<String> borrow(@PathVariable Long id,
            @RequestParam(defaultValue="false") boolean failAfterUpdate){
        borrowService.borrow(id,failAfterUpdate);
        return ResponseEntity.ok("Book borrowed successfully");
    }
}
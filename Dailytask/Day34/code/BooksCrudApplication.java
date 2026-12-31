package com.janus.day34;

import java.net.URI;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.stereotype.Repository;
import org.springframework.web.bind.annotation.*;

@SpringBootApplication
public class BooksCrudApplication {
    public static void main(String[] args){SpringApplication.run(BooksCrudApplication.class,args);}
}
record BookRequest(@NotBlank String title,@NotBlank String author,@Positive double price){}
record BookResponse(Long id,String title,String author,double price){}

@Repository
class BookRepository {
    private final Map<Long,BookResponse> data=new ConcurrentHashMap<>();
    private final AtomicLong ids=new AtomicLong(1);
    List<BookResponse> findAll(int page,int size){
        List<BookResponse> all=data.values().stream().sorted(Comparator.comparing(BookResponse::id)).toList();
        int safePage=Math.max(0,page), safeSize=Math.max(1,Math.min(size,100));
        int start=Math.min(safePage*safeSize,all.size());
        return all.subList(start,Math.min(start+safeSize,all.size()));
    }
    Optional<BookResponse> findById(Long id){return Optional.ofNullable(data.get(id));}
    BookResponse save(BookRequest request){
        long id=ids.getAndIncrement();
        BookResponse book=new BookResponse(id,request.title(),request.author(),request.price());
        data.put(id,book);return book;
    }
    Optional<BookResponse> update(Long id,BookRequest request){
        if(!data.containsKey(id))return Optional.empty();
        BookResponse book=new BookResponse(id,request.title(),request.author(),request.price());
        data.put(id,book);return Optional.of(book);
    }
    boolean delete(Long id){return data.remove(id)!=null;}
}
@Service
class BookService {
    private final BookRepository repository;
    BookService(BookRepository repository){this.repository=repository;}
    List<BookResponse> all(int page,int size){return repository.findAll(page,size);}
    BookResponse one(Long id){return repository.findById(id).orElseThrow(()->new NoSuchElementException("Book not found"));}
    BookResponse create(BookRequest request){return repository.save(request);}
    BookResponse update(Long id,BookRequest request){return repository.update(id,request).orElseThrow(()->new NoSuchElementException("Book not found"));}
    void delete(Long id){if(!repository.delete(id))throw new NoSuchElementException("Book not found");}
}
@RestController
@RequestMapping("/api/v1/books")
class BookController {
    private final BookService service;
    BookController(BookService service){this.service=service;}
    @GetMapping List<BookResponse> all(@RequestParam(defaultValue="0") int page,
            @RequestParam(defaultValue="10") int size){return service.all(page,size);}
    @GetMapping("/{id}") BookResponse one(@PathVariable Long id){return service.one(id);}
    @PostMapping ResponseEntity<BookResponse> create(@Valid @RequestBody BookRequest request){
        BookResponse book=service.create(request);
        return ResponseEntity.created(URI.create("/api/v1/books/"+book.id())).body(book);
    }
    @PutMapping("/{id}") BookResponse update(@PathVariable Long id,@Valid @RequestBody BookRequest request){return service.update(id,request);}
    @DeleteMapping("/{id}") ResponseEntity<Void> delete(@PathVariable Long id){service.delete(id);return ResponseEntity.noContent().build();}
}
@RestControllerAdvice
class BookErrorHandler {
    @ExceptionHandler(NoSuchElementException.class)
    ResponseEntity<ProblemDetail> notFound(NoSuchElementException ex){
        ProblemDetail problem=ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND,ex.getMessage());
        problem.setTitle("Book not found");return ResponseEntity.status(HttpStatus.NOT_FOUND).body(problem);
    }
}
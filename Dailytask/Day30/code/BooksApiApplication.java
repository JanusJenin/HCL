package com.janus.day30;

import java.lang.annotation.*;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import jakarta.validation.*;
import jakarta.validation.constraints.*;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.http.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

@SpringBootApplication
public class BooksApiApplication {
    public static void main(String[] args) { SpringApplication.run(BooksApiApplication.class, args); }
}
@Target({ElementType.FIELD, ElementType.PARAMETER}) @Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy=IsbnValidator.class)
@interface ValidIsbn {
    String message() default "ISBN must contain 10 or 13 digits";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
class IsbnValidator implements ConstraintValidator<ValidIsbn,String> {
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null) return false;
        return value.replace("-", "").matches("\\d{10}|\\d{13}");
    }
}
record BookRequest(@NotBlank @Size(max=120) String title, @NotBlank String author,
                   @Positive double price, @ValidIsbn String isbn) {}
record Book(Long id, String title, String author, double price, String isbn) {}

@RestController @RequestMapping("/api/v1/books")
class BookController {
    private final Map<Long,Book> books = new ConcurrentHashMap<>();
    private final AtomicLong ids = new AtomicLong(1);
    @PostMapping ResponseEntity<Book> create(@Valid @RequestBody BookRequest request) {
        long id=ids.getAndIncrement();
        Book book=new Book(id,request.title(),request.author(),request.price(),request.isbn());
        books.put(id,book);
        return ResponseEntity.created(java.net.URI.create("/api/v1/books/"+id)).body(book);
    }
    @GetMapping java.util.List<Book> all(){ return books.values().stream().sorted(java.util.Comparator.comparing(Book::id)).toList(); }
    @GetMapping("/{id}") ResponseEntity<Book> one(@PathVariable Long id){
        Book book=books.get(id);return book==null?ResponseEntity.notFound().build():ResponseEntity.ok(book);
    }
    @PutMapping("/{id}") ResponseEntity<Book> update(@PathVariable Long id,@Valid @RequestBody BookRequest request){
        if(!books.containsKey(id))return ResponseEntity.notFound().build();
        Book book=new Book(id,request.title(),request.author(),request.price(),request.isbn());
        books.put(id,book);return ResponseEntity.ok(book);
    }
    @DeleteMapping("/{id}") ResponseEntity<Void> delete(@PathVariable Long id){
        return books.remove(id)==null?ResponseEntity.notFound().build():ResponseEntity.noContent().build();
    }
}
@RestControllerAdvice
class GlobalErrorHandler {
    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<ProblemDetail> validation(MethodArgumentNotValidException ex) {
        ProblemDetail problem=ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);
        problem.setTitle("Validation failed");
        problem.setDetail("Please correct the invalid fields.");
        Map<String,String> errors=new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(e->errors.put(e.getField(),e.getDefaultMessage()));
        problem.setProperty("fieldErrors",errors);
        return ResponseEntity.badRequest().body(problem);
    }
}
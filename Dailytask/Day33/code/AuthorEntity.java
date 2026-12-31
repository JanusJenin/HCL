package com.janus.day33;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "authors")
public class AuthorEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @OneToMany(mappedBy = "author", cascade = CascadeType.ALL,
            orphanRemoval = true)
    private List<BookEntity> books = new ArrayList<>();

    protected AuthorEntity() {
    }

    public AuthorEntity(String name) { this.name = name; }

    public void addBook(BookEntity book) {
        books.add(book);
        book.setAuthor(this);
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public List<BookEntity> getBooks() { return books; }
}

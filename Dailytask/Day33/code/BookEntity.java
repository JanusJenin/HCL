package com.janus.day33;

import jakarta.persistence.*;

@Entity
@Table(name = "books")
public class BookEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "author_id", nullable = false)
    private AuthorEntity author;

    @Version
    private Long version;

    protected BookEntity() {
    }

    public BookEntity(String title) {
        this.title = title;
    }

    public void setAuthor(AuthorEntity author) { this.author = author; }
    public Long getId() { return id; }
    public String getTitle() { return title; }
}

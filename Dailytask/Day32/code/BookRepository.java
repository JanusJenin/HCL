package com.janus.day32;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookRepository extends JpaRepository<BookEntity, Long> {
    List<BookEntity> findByAuthorContainingIgnoreCase(String author);
    List<BookEntity> findByTitleContainingIgnoreCase(String title);
}

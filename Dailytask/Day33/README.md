# Day 33 - Spring Data JPA Part 2

Add entity relationships, pagination, sorting and transaction handling.

## Relationship
One Author has many Books. Each Book belongs to one Author. The Book side owns the relationship through author_id.

## API examples
```http
GET /api/v1/books?page=0&size=5&sort=title,asc
GET /api/v1/authors/1/books
```

Use Pageable and Sort for collection endpoints. Avoid N+1 queries with a fetch join or entity graph. Use @Transactional for multi-step borrowing; if one step fails, all changes must roll back. Use @Version for optimistic locking.

## Verify
- Author/Book relationship works.
- Pagination and sorting work.
- Rollback is demonstrated.
- Concurrent update is detected.
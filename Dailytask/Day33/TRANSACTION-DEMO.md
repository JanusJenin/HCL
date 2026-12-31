# Day 33 – Transaction Rollback Demo

1. Create an author using POST /api/v1/authors with `{"name":"Janus"}`.
2. Create a book using POST /api/v1/books with `{"title":"Java Basics","price":450,"authorId":1}`.
3. Call POST /api/v1/books/1/borrow?failAfterUpdate=true.
4. The service sets borrowed=true and deliberately throws an exception inside the @Transactional method.
5. Read the book again. The database change must have rolled back; borrowed remains false.
6. Call POST /api/v1/books/1/borrow without the query parameter. The operation should commit.

The rollback check must be performed against a running MySQL database. Record the actual HTTP responses and database state after running the test.

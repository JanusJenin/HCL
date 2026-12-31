package com.janus.day31;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@Schema(name = "BookResponse", description = "Book details returned by the API")
record BookResponse(
        @Schema(example = "101") Long id,
        @Schema(example = "Java Fundamentals") String title,
        @Schema(example = "Ravi Kumar") String author) {
}

@RestController
class BookApiDocumentation {

    @Operation(summary = "List books",
            description = "Returns the books in the catalogue.")
    @ApiResponse(responseCode = "200", description = "Books returned")
    @ApiResponse(responseCode = "500", description = "Unexpected server error")
    @GetMapping("/api/v1/documentation/books")
    String listBooks() {
        return "Use the actual BooksController for the API response.";
    }
}

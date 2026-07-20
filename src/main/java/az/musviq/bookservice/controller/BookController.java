package az.musviq.bookservice.controller;

import az.musviq.bookservice.dto.request.CreateBookRequest;
import az.musviq.bookservice.dto.response.BookResponse;
import az.musviq.bookservice.service.concrete.BookService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/books")
@RequiredArgsConstructor
@Tag(name="Books Api", description = "Endpoints for managing books in the library system.")
public class BookController {
    private final BookService bookService;

    @Operation(summary = "Create a new book", description = "Creates a new book and stores it in the system.")
    @ApiResponse(responseCode = "201", description = "Book created successfully")
    @PostMapping
    public ResponseEntity<BookResponse> create(@Valid @RequestBody CreateBookRequest createBookRequest) {
        return ResponseEntity.status(HttpStatus.CREATED).body(bookService.create(createBookRequest));
    }

    @Operation(summary = "Retrieve all books",
            description = "Returns a list of all active books.")
    @ApiResponse(responseCode = "200", description = "Books retrieved successfully")
    @GetMapping
    public ResponseEntity<List<BookResponse>> findAll() {
        return ResponseEntity.ok(bookService.findAll());
    }

    @Operation(summary = "Retrieve books with pagination",
            description = "Returns a paginated list of books using page, size, and sort parameters.")
    @ApiResponse(responseCode = "200", description = "Paginated list retrieved successfully")
    @GetMapping("/page")
    public ResponseEntity<Page<BookResponse>> searchByPage(Pageable pageable) {
        return ResponseEntity.ok(bookService.findAllByPage(pageable));
    }

    @Operation(summary = "Retrieve a book by ID", description = "Returns the details of a specific book identified by its ID.")
    @ApiResponse(responseCode = "200", description = "Book found")
    @GetMapping("{id}")
    public ResponseEntity<BookResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(bookService.findById(id));
    }

    @Operation(summary = "Update an existing book",
            description = "Updates the information of an existing book.")
    @ApiResponse(responseCode = "200", description = "Book updated successfully")
    @PutMapping("{id}")
    public ResponseEntity<BookResponse>  update(@PathVariable Long id, @Valid @RequestBody CreateBookRequest createBookRequest) {
        return ResponseEntity.ok(bookService.update(id, createBookRequest));
    }

    @Operation(summary = "Search books",
            description = "Searches books by title or author with pagination support.")
    @ApiResponse(responseCode = "200", description = "Search completed successfully")
    @GetMapping("/search")
    public ResponseEntity<Page<BookResponse>> searchByTitleOrAuthor(@RequestParam String keyword, Pageable pageable) {
        return ResponseEntity.ok(bookService.searchByTitleOrAuthor(keyword,pageable));
    }

    @Operation(summary = "Deactivate a book",
            description = "Marks a book as inactive instead of permanently deleting it.")
    @ApiResponse(responseCode = "204", description = "Book deactivated successfully")
    @DeleteMapping("{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(@PathVariable Long id) {
        bookService.deactivateBook(id);
    }

}


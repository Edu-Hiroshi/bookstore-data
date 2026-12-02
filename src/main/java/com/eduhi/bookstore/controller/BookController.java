package com.eduhi.bookstore.controller;

import com.eduhi.bookstore.dto.BookDto;
import com.eduhi.bookstore.dto.BookRecordDto;
import com.eduhi.bookstore.dto.BooksProjection;
import com.eduhi.bookstore.exception.NotFoundException;
import com.eduhi.bookstore.services.BookService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/bookstore/books")
public class BookController {

    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    @PostMapping
    public ResponseEntity<BookDto> saveBook (@RequestBody @Valid BookRecordDto bookRecordDto)
            throws NotFoundException {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(BookDto.from(bookService.saveBook(bookRecordDto)));
    }

    @GetMapping("/")
    public ResponseEntity<BookDto> getBookById(@RequestParam(value = "book-id") UUID id)
            throws NotFoundException {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(BookDto.from(bookService.getBookById(id)));
    }

    @GetMapping("/publisher_id/{id}")
    public ResponseEntity<List<BookDto>> findBooksByPublisherId(@PathVariable UUID id) {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(bookService
                    .findBooksByPublisherId(id)
                    .stream()
                    .map(BookDto::from)
                    .toList());
    }

    @GetMapping
    public ResponseEntity<List<BookDto>> getAllBooks() {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(bookService
                    .getAllBooks()
                    .stream()
                    .map(BookDto::from)
                    .toList());
    }

    @GetMapping("/all")
    public ResponseEntity<List<BooksProjection>> getAllBooksWithPublisher() {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(bookService.getAllBooksWithPublisherAndAuthors());
    }

    @GetMapping("/page/{page}/size/{size}")
    public ResponseEntity<Page<BooksProjection>> getAllBooksWithPublisherPage(@PathVariable Integer page,
                                                                              @PathVariable Integer size) {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(bookService.getAllBooksWithPublisherAndAuthorsPage(page, size));
    }

    @PutMapping(value = "/{id}")
    public ResponseEntity<BookDto> updateBook(@PathVariable(value = "id") UUID id,
                                              @RequestBody @Valid BookRecordDto bookRecordDto)
            throws NotFoundException {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(BookDto.from(bookService.updateBook(
                        id,
                        bookRecordDto)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteBook(@PathVariable UUID id) {
        bookService.deleteBook(id);
        return ResponseEntity
                .status(HttpStatus.NO_CONTENT)
                .body("Book deleted successfully.");
    }
}

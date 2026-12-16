package com.eduhi.bookstore.controller;

import com.eduhi.bookstore.dto.BookRecordDto;
import com.eduhi.bookstore.dto.BooksProjection;
import com.eduhi.bookstore.configs.JwtAuthenticationFilter;
import com.eduhi.bookstore.models.BookEntity;
import com.eduhi.bookstore.services.BookService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import tools.jackson.databind.json.JsonMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// AutoConfigureMockMvc to circumvent spring security
@AutoConfigureMockMvc(addFilters = false)
@WebMvcTest(controllers = BookController.class)
public class BookControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JsonMapper jsonMapper;

    private BookRecordDto bookRecordDto;

    @MockitoBean
    private BookService bookService;

    // mocked because the MVC test slice (the loaded web layer of the application) discovers the
    // auth filter, @AutoConfigureMockMvc(addFilters = false) then disables it
    @MockitoBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @BeforeEach
    public void init() {
        UUID publisherId = UUID.randomUUID();
        UUID authorId = UUID.randomUUID();
        bookRecordDto = new BookRecordDto(
                "new Book",
                publisherId,
                Set.of(authorId),
                "A new review");
    }

    @Test
    @DisplayName("Returns created after saving a new book with a review")
    public void saveBookReturnCreated() throws Exception {
        BookEntity savedBook = new BookEntity();
        savedBook.setId(UUID.randomUUID());
        savedBook.setTitle(bookRecordDto.title());

        given(bookService.saveBook(any(BookRecordDto.class))).willReturn(savedBook);

        ResultActions response = mockMvc.perform(
            post("/bookstore/books")
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(bookRecordDto))
        );

        response.andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value(bookRecordDto.title()));
    }

    @Test
    @DisplayName("Returns all books")
    void getAllBooksReturnsBooks() throws Exception {
        BookEntity firstBook = new BookEntity();
        firstBook.setId(UUID.randomUUID());
        firstBook.setTitle("First book");

        BookEntity secondBook = new BookEntity();
        secondBook.setId(UUID.randomUUID());
        secondBook.setTitle("Second book");

        given(bookService.getAllBooks()).willReturn(List.of(firstBook, secondBook));

        ResultActions response = mockMvc.perform(get("/bookstore/books"));

        response.andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].title").value("First book"))
                .andExpect(jsonPath("$[1].title").value("Second book"));

        // checks if the mocked "getAllBooks()" service was called
        verify(bookService).getAllBooks();
    }

    @Test
    @DisplayName("Returns book by id")
    public void getBookByIdReturnsBook() throws Exception {
        UUID bookId = UUID.randomUUID();
        BookEntity savedBook = new BookEntity();
        savedBook.setId(bookId);
        savedBook.setTitle(bookRecordDto.title());

        given(bookService.getBookById(savedBook.getId())).willReturn(savedBook);

        // passes the RequestParam to the URI
        ResultActions response = mockMvc.perform(
                get("/bookstore/books/").param("book-id", bookId.toString())
        );

        response.andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value(bookRecordDto.title()));
    }

    @Test
    @DisplayName("Returns list of bookDto by publisher id")
    public void findBooksByPublisherIdReturnsBooks() throws Exception {
        UUID publisherId = UUID.randomUUID();
        BookEntity firstBook = new BookEntity();
        firstBook.setId(UUID.randomUUID());
        firstBook.setTitle("First book");

        BookEntity secondBook = new BookEntity();
        secondBook.setId(UUID.randomUUID());
        secondBook.setTitle("Second book");

        given(bookService.findBooksByPublisherId(publisherId)).willReturn(List.of(firstBook, secondBook));

        // done by using path variable to test how different solutions work
        ResultActions response = mockMvc.perform(
                get("/bookstore/books/publisher_id/" + publisherId)
        );

        response.andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].title").value("First book"))
                .andExpect(jsonPath("$[1].title").value("Second book"));

        verify(bookService).findBooksByPublisherId(publisherId);
    }

    // interface could not be mocked with Mockito, so TestBooksProjection was created
    // so that Jackson would be able to serialize it
    @Test
    @DisplayName("Returns all books (BooksProjection) with info")
    void getAllBooksWithPublisherReturnsBooks() throws Exception {
        UUID bookId = UUID.randomUUID();
        BooksProjection book = new TestBooksProjection(
                bookId,
                "First book",
                "First publisher",
                Set.of("First author", "Second author"));

        given(bookService.getAllBooksWithPublisherAndAuthors()).willReturn(List.of(book));

        ResultActions response = mockMvc.perform(get("/bookstore/books/all"));

        response.andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(bookId.toString()))
                .andExpect(jsonPath("$[0].title").value("First book"))
                .andExpect(jsonPath("$[0].publisher").value("First publisher"))
                .andExpect(jsonPath("$[0].authors.length()").value(2));

        verify(bookService).getAllBooksWithPublisherAndAuthors();
    }

    @Test
    @DisplayName("Returns paginated books (BooksProjection) with info")
    void getAllBooksWithPublisherPageReturnsPaginatedBooks() throws Exception {
        UUID bookId = UUID.randomUUID();
        BooksProjection book = new TestBooksProjection(
                bookId,
                "First book",
                "First publisher",
                Set.of("First author"));

        Page<BooksProjection> page = new PageImpl<>(
                List.of(book),
                PageRequest.of(0, 2),
                3);

        given(bookService.getAllBooksWithPublisherAndAuthorsPage(0, 2)).willReturn(page);

        ResultActions response = mockMvc.perform(get("/bookstore/books/page/0/size/2"));
        
        response.andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].id").value(bookId.toString()))
                .andExpect(jsonPath("$.content[0].title").value("First book"))
                .andExpect(jsonPath("$.content[0].publisher").value("First publisher"))
                .andExpect(jsonPath("$.content[0].authors.length()").value(1))
                .andExpect(jsonPath("$.totalElements").value(3))
                .andExpect(jsonPath("$.totalPages").value(2));

        verify(bookService).getAllBooksWithPublisherAndAuthorsPage(0, 2);
    }

    // implementation that supplies the same getters but can be serialized normally
    public static class TestBooksProjection implements BooksProjection {
        private final UUID id;
        private final String title;
        private final String publisher;
        private final Set<String> authors;

        public TestBooksProjection(UUID id,
                                   String title,
                                   String publisher,
                                   Set<String> authors) {
            this.id = id;
            this.title = title;
            this.publisher = publisher;
            this.authors = authors;
        }

        @Override
        public UUID getId() {
            return id;
        }

        @Override
        public String getTitle() {
            return title;
        }

        @Override
        public String getPublisher() {
            return publisher;
        }

        @Override
        public Set<String> getAuthors() {
            return authors;
        }
    }

    @Test
    @DisplayName("Returns updated book")
    void updateBookReturnsUpdatedBook() throws Exception {
        UUID bookId = UUID.randomUUID();
        BookEntity updatedBook = new BookEntity();
        updatedBook.setId(bookId);
        updatedBook.setTitle(bookRecordDto.title());

        given(bookService.updateBook(bookId, bookRecordDto)).willReturn(updatedBook);

        ResultActions response = mockMvc.perform(
            put("/bookstore/books/" + bookId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(bookRecordDto))
        );

        response.andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(bookId.toString()))
                .andExpect(jsonPath("$.title").value(bookRecordDto.title()));

        verify(bookService).updateBook(bookId, bookRecordDto);
    }

    @Test
    @DisplayName("Returns response entity informing the deletion of the book")
    void deleteBookReturnsResponse() throws Exception {
        UUID bookId = UUID.randomUUID();

        ResultActions response = mockMvc.perform(delete("/bookstore/books/" + bookId));

        response.andExpect(status().isNoContent());

        verify(bookService).deleteBook(bookId);
    }
}
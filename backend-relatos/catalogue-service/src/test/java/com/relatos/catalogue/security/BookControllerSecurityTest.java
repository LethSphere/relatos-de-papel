package com.relatos.catalogue.security;

import com.relatos.catalogue.controller.BookController;
import com.relatos.catalogue.dto.BookRequest;
import com.relatos.catalogue.dto.BookResponse;
import com.relatos.catalogue.service.BookService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.test.web.servlet.MockMvc;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(BookController.class)
@Import(SecurityConfig.class)
class BookControllerSecurityTest {
    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private BookService bookService;

    @MockBean
    private AccessTokenAuthenticationFilter authenticationFilter;

    @BeforeEach
    void setUp() throws Exception {
        doAnswer(invocation -> {
            jakarta.servlet.http.HttpServletRequest request = invocation.getArgument(0);
            jakarta.servlet.http.HttpServletResponse response = invocation.getArgument(1);
            jakarta.servlet.FilterChain chain = invocation.getArgument(2);
            chain.doFilter(request, response);
            return null;
        }).when(authenticationFilter).doFilter(any(), any(), any());
    }

    @Test
    void getBooksIsPublic() throws Exception {
        BookResponse response = new BookResponse();
        response.setId(1L);
        response.setTitle("Relatos de Papel Vol. 1");
        when(bookService.findAllVisible()).thenReturn(List.of(response));

        mockMvc.perform(get("/books"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1L))
                .andExpect(jsonPath("$[0].title").value("Relatos de Papel Vol. 1"));
    }

    @Test
    void createBookRequiresAuthentication() throws Exception {
        String payload = """
                {
                  "title":"Nuevo libro",
                  "author":"Autor",
                  "isbn":"9780300000999",
                  "category":"Fantasía",
                  "publicationDate":"2026-01-01",
                  "price":10.50,
                  "rating":4.5,
                  "stock":5,
                  "visible":true,
                  "description":"Desc",
                  "imageUrl":"https://example.com/book.jpg"
                }
                """;

        mockMvc.perform(post("/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void createBookSucceedsWhenUserIsAuthenticated() throws Exception {
        BookResponse response = new BookResponse();
        response.setId(77L);
        response.setTitle("Nuevo libro");
        when(bookService.create(any(BookRequest.class))).thenReturn(response);

        String payload = """
                {
                  "title":"Nuevo libro",
                  "author":"Autor",
                  "isbn":"9780300000999",
                  "category":"Fantasía",
                  "publicationDate":"2026-01-01",
                  "price":10.50,
                  "rating":4.5,
                  "stock":5,
                  "visible":true,
                  "description":"Desc",
                  "imageUrl":"https://example.com/book.jpg"
                }
                """;

        mockMvc.perform(post("/books")
                        .with(SecurityMockMvcRequestPostProcessors.user("admin").roles("ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(77L))
                .andExpect(jsonPath("$.title").value("Nuevo libro"));
    }
}

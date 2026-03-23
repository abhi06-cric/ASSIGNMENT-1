package com.example.library;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class LibraryManagementSystemApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void loginPageLoads() throws Exception {
        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Sample Credentials")));
    }

    @Test
    void memberCanViewBooksButCannotOpenIssueDesk() throws Exception {
        mockMvc.perform(get("/books").with(user("member").roles("MEMBER")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Books available in the library")));

        mockMvc.perform(get("/issues").with(user("member").roles("MEMBER")))
                .andExpect(status().isForbidden());
    }

    @Test
    void librarianCanAccessIssueDesk() throws Exception {
        mockMvc.perform(get("/issues").with(user("librarian").roles("LIBRARIAN")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Issue and return books")));
    }
}

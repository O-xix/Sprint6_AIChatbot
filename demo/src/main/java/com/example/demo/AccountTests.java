package com.example.demo;

import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.springframework.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.test.web.servlet.response.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import com.example.demo.model.AppUser;
import com.example.demo.repository.AppUserRepo;
import com.example.demo.service.UserService;

import io.micrometer.core.annotation.TimedSet;

@SpringBootTest
@AutoConfigureMockMvc

class AccountTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserService userService;

    @Autowired
    private AppUserRepo userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    public void testDeleteAccount() throws Exception {
        // Create a test user
        AppUser testUser = new AppUser();
        testUser.setEmail("test@example.com");
        testUser.setPassword(passwordEncoder.encode("password"));
        userRepository.save(testUser);

        // Perform the delete account request
        mockMvc.perform(post("/delete-account")
                .with(csrf())
                .param("email", testUser.getEmail()))
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    void weakPasswordsAreRejected() throws Exception {
        mockMvc.perform(post("/register")
                .with(csrf())
                .param("email", "test@example.com")
                .param("password", "weakpass"))
                .andExpect(model().attributeHasFieldErrors("user", "password"));
    }

    @Test
    void loginWorksOnlyWithTheRightPassword() throws Exception {
        userService.register("login@example.com", "Secret123!");

        mvc.perform(formLogin("/login").userParameter("username").user("login").password("Secret123!"))
                .andExpect(authenticated());
        mvc.perform(formLogin("/login").userParameter("username").user("login").password("WrongPassword"))
                .andExpect(unauthenticated());
}
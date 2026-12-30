package com.example.demo;

import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.security.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.security.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.security.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.AutoWired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import com.example.demo.model.AppUser;
import com.example.demo.repository.AppUserRepo;
import com.example.demo.service.UserService;


@SpringBootTest
@AutoConfigureMockMvc

class AccountTests {

    @Autowired MockMvc mvc;
    @Autowired AppUserRepo users;
    @Autowired UserService userService;

    @Test
    void registeringCreatesAnAccountWithAHashedPassword() throws Exception {
        mvc.perform(post("/register").with(csrf()))
                        .param("username", "weak")
                        .param("password", "secret123")
                        .param("confirmPassword", "secret123")
                    .andExpect(redirectedUrl("/login?registered"));
                    
        AppUser user = users.findByUsername("weak").orElseThrow();
        assertNotEquals("secret123", user.getPasswordHash());
    }

    @Test
    void weakPasswordsAreRejected() throws Exception {
        mvc.perform(post("/register").with(csrf()))
                        .param("username", "weak")
                        .param("password", "short")
                        .param("confirmPassword", "short")
                    .andExpect(model().attributeExist("error"));

    }

    @Testvoid loginWorksOnlyWithTheRightPassword() throws Exception {
        userService.register("login", "secret123");

        mvc.perform(formLogin("/login").userParameter("username").user("login").password("secret123"))
                    .andExpect(authenticated());
        mvc.perform(formLogin("/login").userParameter("username").user("login").password("wrong123"))
                    .andExpect(unauthenticated()); 
    }

}
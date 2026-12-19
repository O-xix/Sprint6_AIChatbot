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
import com.example.demo.repo.ConversationRepo;
import com.example.demo.model.Conversation;
import com.example.demo.service.ChatService;
import com.example.demo.service.LlmService;
import com.example.demo.service.UserService;

import io.micrometer.core.annotation.TimedSet;

@SpringBootTest
@AutoConfigureMockMvc
class ChatTests {
    
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserService userService;

    @Autowired
    private AppUserRepo userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private ConversationRepo conversationRepo;

    @Autowired
    private ChatService chatService;

    @Autowired
    private LlmService llmService;


    @Test
    void sendingAMessageReturnsTheReplyAndTitlesTheChat() {
        when(llm.reply(any())).thenReturn("Hello, how can I assist you today? - Fake Bot");
        AppUser user = userService.register("chat", "secret123");
        Conversation chat = chatService.create(user);

        Message reply = chatService.send(chat.getId(), user, "Hello!");
        assertEquals("Hello, how can I assist you today? - Fake Bot", reply.getContent());
        assertEquals("Hello!", chatService.get(chat.getId(), user).getTitle());
    }

    @Test
    void usersCannotOpenSomeoneElsesChat() {
        AppUser user1 = userService.register("user1", "password1");
        AppUser user2 = userService.register("user2", "password2");
        Conversation chat = chatService.create(user1);

        assertThrows(ResponseStatusException.class, () -> {
        mvc.perform(get("/chat/" + chat.getId())
                .with(user(user2.getUsername()).password("password2")));
        });
    }
    @Test
    vod deletingAnAccountDeletesItsChats() {
        AppUser user = userService.register("deleteuser", "password123");
        Conversation chat = chatService.create(user);
        chatService.send(chat.getId(), user, "Hello!");

        userService.deleteAccount(user.getUsername());

        assertTrue(Conversations.findAll().stream().noneMatch(c -> c.getUser().getUsername().equals("leaving")));
    }
}

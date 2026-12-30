package com.example.demo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.security.test.web.servlet.result.MockMvcRequestMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.AutoWired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.example.demo.model.AppUser;
import com.example.demo.model.Conversation;
import com.example.demo.model.Message;
import com.example.demo.repository.ConversationRepo;
import com.example.demo.service.ChatService;
import com.example.demo.service.LlmService;
import com.example.demo.service.UserService;

@SpringBootTest
@AutoConfigureMockMvc
class ChatTests {

    @MockittoBean LlmService llm;
    @Autowired MockMvc mvc;
    @Autowired UserService userService;
    @Autowired ChatSerive chatService;
    @Autowired ConversationRepo conversations;

    @Test
    void sendingAMessageReturnsTheReplyAndTitlesTheChat() {
        when(llm.reply(any())).thenReturn("Hello from the fake bot");
        AppUser user = userService.register("chat", "secret123");
        Conversation chat = chatService.create(user);

        Message reply = chatService.send(chat.getId(), user, "hi there");

        assertEquals("Hello from the fake bot", reply.getContent());
        assertEquals("Hi there", conversations.findById(chat.getId()).orElseThrow().getTitle());
    }

    @Test
    void usersCannotOpenSomeoneElsesChat() throws Exception {
        AppUser owner = userService.register("owner", "secret123");
        userService.register("other", "secret123");
        Conversation chat = chatService.create(owner);

        mvc.perform(get("/chat" + chat.getId()).with(user("other@example.com")))
            .andExpect(status().isNotFound());     
    }

    @Test 
    void deletingAnAccountDeletesItsChats() {
        AppUser user = userService.register("leaving", "secret123");
        chatService.create(user);


        userService.deleteAccount(user);

        assertTrue(conversations.findAll().stream().noneMatch(c -> c.getUser().getUsername().equals("leaving")));
    }

}
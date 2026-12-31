package com.example.demo.controller;

import java.security.Principal;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.example.demo.model.AppUser;
import com.example.demo.model.Message;
import com.example.demo.service.ChatService;
import com.example.demo.service.UserService;

@RestController
public class ChatApiController {
    
    public record SendRequest(String message) {}

    public record SendResponse(String reply, String title) {}

    private final ChatService chatService;
    private final UserService userService;

    public ChatApiController(ChatService chatService, UserService userService) {
        this.chatService = chatService;
        this.userService = userService;
    }

    @PostMapping("/api/chat/{id}/messages") 
    public SendResponse send(@PathVariable Long id, @RequestBody SendRequest request, Principal principal) {
        AppUser user = userService.getByUsername(principal.getName());
        Message reply = chatService.send(id, user, request.message());
        return new SendResponse(reply.getContent(), reply.getConversation().getTitle());
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, String>> handleError(ResponseStatusException e) {
        return ResponseEntity.status(e.getStatusCode()).body(Map.of("error", e.getReason()));
    }






}

package com.example.springaiweb.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 聊天控制器
 * 处理聊天相关的HTTP请求
 */
@RestController
@RequestMapping("/chat")
public class ChatController {
    private final ChatClient chatClient;

    /**
     * 构造函数注入聊天客户端
     * @param chatClient 聊天客户端实例
     */
    public ChatController(ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    /**
     * 处理聊天请求
     * @param prompt 用户输入的提示词
     * @return 包含AI响应的HTTP响应实体
     */
    @GetMapping("")
    public ResponseEntity<?> chat(String prompt) {
        String body = this.chatClient.prompt(prompt)
                .call()
                .content();
        return ResponseEntity.ok(body);
    }
}

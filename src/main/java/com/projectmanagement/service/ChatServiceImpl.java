package com.projectmanagement.service;

import com.projectmanagement.Modal.Chat;
import com.projectmanagement.repository.ChatRepository;
import org.springframework.stereotype.Service;

@Service
public class ChatServiceImpl implements ChatService{
    private ChatRepository chatRepository;
    @Override
    public Chat createChart(Chat chat) {
        return chatRepository.save(chat);
    }
}

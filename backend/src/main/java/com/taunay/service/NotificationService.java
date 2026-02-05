package com.taunay.service;

import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final SimpMessagingTemplate messagingTemplate;

    public void notifyNewAlbum(Long albumId, String albumNome, String artistaNome) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("type", "ALBUM_CREATED");
        payload.put("albumId", albumId);
        payload.put("albumNome", albumNome);
        payload.put("artistaNome", artistaNome);
        payload.put("timestamp", LocalDateTime.now().toString());

        messagingTemplate.convertAndSend("/topic/notifications", payload);
    }
}

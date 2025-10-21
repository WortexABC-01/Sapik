package kz.benomads.saparbackend.service.impl;

import kz.benomads.saparbackend.dto.ContactMessageRequest;
import kz.benomads.saparbackend.service.ContactService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class ContactServiceImpl implements ContactService {

    private final RestTemplate restTemplate;

    @Value("${telegram.bot.token}")
    private String telegramBotToken;

    @Value("${telegram.chat.id}")
    private String telegramChatId;

    @Override
    public void sendContactMessage(ContactMessageRequest request) {
        try {
            sendMessageToTelegram(request);
            // Future enhancement: Also send to email or other channels
        } catch (Exception e) {
            log.error("Error sending contact message", e);
            throw new RuntimeException("Failed to send contact message", e);
        }
    }

    private void sendMessageToTelegram(ContactMessageRequest request) {
        if (!StringUtils.hasText(telegramBotToken) || !StringUtils.hasText(telegramChatId)) {
            log.warn("Telegram bot token or chat ID not configured. Skipping telegram notification.");
            return;
        }

        String telegramApiUrl = "https://api.telegram.org/bot" + telegramBotToken + "/sendMessage";

        // Format message nicely
        String message = formatMessageForTelegram(request);

        // Create request payload
        Map<String, Object> payload = new HashMap<>();
        payload.put("chat_id", telegramChatId);
        payload.put("text", message);
        payload.put("parse_mode", "Markdown");

        // Set up headers
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        // Make the request
        HttpEntity<Map<String, Object>> requestEntity = new HttpEntity<>(payload, headers);
        
        try {
            restTemplate.postForEntity(telegramApiUrl, requestEntity, Object.class);
            log.info("Contact message sent to Telegram successfully");
        } catch (Exception e) {
            log.error("Failed to send message to Telegram", e);
            throw new RuntimeException("Failed to send message to Telegram", e);
        }
    }

    private String formatMessageForTelegram(ContactMessageRequest request) {
        return """
                📨 *Новое сообщение с сайта Sapar*
                
                👤 *Имя*: %s
                📧 *Email*: %s
                📝 *Тема*: %s
                
                💬 *Сообщение*:
                %s
                """.formatted(
                        request.getName(),
                        request.getEmail(),
                        StringUtils.hasText(request.getSubject()) ? request.getSubject() : "Не указана",
                        request.getMessage()
                );
    }
} 
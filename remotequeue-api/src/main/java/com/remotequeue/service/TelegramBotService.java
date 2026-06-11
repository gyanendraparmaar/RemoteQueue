package com.remotequeue.service;

import com.remotequeue.dto.response.QueuePositionResponse;
import com.remotequeue.entity.User;
import com.remotequeue.enums.QueueEntryStatus;
import com.remotequeue.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class TelegramBotService {

    private final UserRepository userRepository;
    private final QueueService queueService;

    @Value("${app.telegram.bot-token:}")
    private String botToken;

    private final RestTemplate restTemplate = new RestTemplate();

    public String handleUpdate(Map<String, Object> update) {
        try {
            Map<String, Object> message = extractMap(update, "message");
            if (message == null) return "ok";

            Map<String, Object> chat = extractMap(message, "chat");
            if (chat == null) return "ok";

            long chatId = ((Number) chat.get("id")).longValue();
            String text = (String) message.getOrDefault("text", "");

            if (text.startsWith("/start")) {
                return handleStart(chatId, text);
            } else if (text.startsWith("/status")) {
                return handleStatus(chatId);
            } else if (text.startsWith("/leave")) {
                return handleLeave(chatId);
            } else {
                sendMessage(chatId, "Available commands:\n/start — Link your RemoteQueue account\n/status — Check your queue position\n/leave — Leave current queue");
            }
        } catch (Exception e) {
            log.error("Error handling Telegram update", e);
        }
        return "ok";
    }

    private String handleStart(long chatId, String text) {
        String[] parts = text.split(" ");
        if (parts.length > 1) {
            try {
                long userId = Long.parseLong(parts[1]);
                Optional<User> userOpt = userRepository.findById(userId);
                if (userOpt.isPresent()) {
                    User user = userOpt.get();
                    user.setTelegramChatId(chatId);
                    userRepository.save(user);
                    sendMessage(chatId, "Linked to " + user.getName() + "'s RemoteQueue account!\n\nUse /status to check your queue position.");
                    return "ok";
                }
            } catch (NumberFormatException ignored) {}
        }
        sendMessage(chatId, "Welcome to RemoteQueue Bot!\n\nTo link your account, use the link from your RemoteQueue profile.\n\nCommands:\n/status — Check queue position\n/leave — Leave queue");
        return "ok";
    }

    private String handleStatus(long chatId) {
        Optional<User> userOpt = userRepository.findByTelegramChatId(chatId);
        if (userOpt.isEmpty()) {
            sendMessage(chatId, "Account not linked. Link your RemoteQueue account first.");
            return "ok";
        }

        List<QueuePositionResponse> active = queueService.getMyActiveQueues(userOpt.get().getId());
        if (active.isEmpty()) {
            sendMessage(chatId, "You're not in any queue right now.");
            return "ok";
        }

        StringBuilder sb = new StringBuilder("Your active queues:\n\n");
        for (QueuePositionResponse q : active) {
            sb.append("📍 ").append(q.getBusinessName()).append("\n");
            sb.append("🎫 Token: ").append(q.getTokenNumber()).append("\n");
            if (q.getStatus() == QueueEntryStatus.CALLED) {
                sb.append("🔔 IT'S YOUR TURN! Head to ").append(q.getCounterName()).append("\n");
            } else {
                sb.append("📊 Position: #").append(q.getPosition()).append(" of ").append(q.getTotalInQueue()).append("\n");
                sb.append("⏱ ~").append(q.getEstimatedWaitMinutes()).append(" min\n");
            }
            sb.append("\n");
        }
        sendMessage(chatId, sb.toString());
        return "ok";
    }

    private String handleLeave(long chatId) {
        Optional<User> userOpt = userRepository.findByTelegramChatId(chatId);
        if (userOpt.isEmpty()) {
            sendMessage(chatId, "Account not linked.");
            return "ok";
        }

        List<QueuePositionResponse> active = queueService.getMyActiveQueues(userOpt.get().getId());
        if (active.isEmpty()) {
            sendMessage(chatId, "You're not in any queue.");
            return "ok";
        }

        try {
            QueuePositionResponse first = active.get(0);
            queueService.leaveQueue(userOpt.get().getId(), first.getEntryId());
            sendMessage(chatId, "You've left the queue at " + first.getBusinessName() + ".");
        } catch (Exception e) {
            sendMessage(chatId, "Failed to leave queue: " + e.getMessage());
        }
        return "ok";
    }

    @Async
    public void notifyCustomerCalled(Long userId, String tokenNumber, String counterName, String businessName) {
        if (botToken == null || botToken.isEmpty()) return;

        userRepository.findById(userId).ifPresent(user -> {
            if (user.getTelegramChatId() != null) {
                String msg = "🔔 YOUR TURN!\n\nToken: " + tokenNumber +
                        "\nBusiness: " + businessName +
                        "\nHead to: " + counterName +
                        "\n\nPlease proceed now!";
                sendMessage(user.getTelegramChatId(), msg);
            }
        });
    }

    private void sendMessage(long chatId, String text) {
        if (botToken == null || botToken.isEmpty()) {
            log.debug("Telegram bot token not configured, skipping message");
            return;
        }
        try {
            String url = "https://api.telegram.org/bot" + botToken + "/sendMessage";
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            Map<String, Object> body = Map.of("chat_id", chatId, "text", text, "parse_mode", "HTML");
            restTemplate.postForObject(url, new HttpEntity<>(body, headers), String.class);
        } catch (Exception e) {
            log.error("Failed to send Telegram message to {}", chatId, e);
        }
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> extractMap(Map<String, Object> parent, String key) {
        Object val = parent.get(key);
        return val instanceof Map ? (Map<String, Object>) val : null;
    }
}

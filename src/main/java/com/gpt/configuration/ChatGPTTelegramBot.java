package com.gpt.configuration;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.ActionType;
import org.telegram.telegrambots.meta.api.methods.send.SendChatAction;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

import java.io.IOException;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Improved ChatGPTTelegramBot
 * - logging
 * - rate limit handling (returns immediately when exceeded)
 * - splits long messages to Telegram-friendly chunks
 * - null-safety and better error messages
 */
@Component
public class ChatGPTTelegramBot extends TelegramLongPollingBot {

    private static final Logger log = LoggerFactory.getLogger(ChatGPTTelegramBot.class);

    private static final int MAX_REQUESTS_PER_MIN = 3;
    private static final int TELEGRAM_MAX_MESSAGE_LENGTH = 4096;

    @Value("${telegram.bot.token}")
    private String botToken;

    @Value("${telegram.bot.name}")
    private String botName;

    private final ChatGPTClient chatGPTClient;

    private final ConcurrentHashMap<Long, UserWindow> userWindows = new ConcurrentHashMap<>();

    public ChatGPTTelegramBot(ChatGPTClient chatGPTClient) {
        this.chatGPTClient = chatGPTClient;
    }

    @Override
    public void onUpdateReceived(Update update) {
        try {
            if (update == null) {
                return;
            }

            if (!update.hasMessage() || update.getMessage().getText() == null) {
                return;
            }

            String messageText = update.getMessage().getText().trim();
            long chatId = update.getMessage().getChatId();

            log.info("Received message from {}: {}", chatId, truncateLog(messageText, 200));

            // command format
            if (!messageText.startsWith("/ask")) {
                sendText(chatId, "Type /ask <your_question>");
                return;
            }

            // rate-limit check
            if (isRateLimited(chatId)) {
                log.warn("Rate limit exceeded for chatId={}", chatId);
                sendText(chatId, "Rate limit exceeded - please wait a minute and try again!");
                return;
            }

            String prompt = messageText.length() > 4 ? messageText.substring(4).trim() : "";
            if (prompt.isEmpty()) {
                sendText(chatId, "Please provide a question after /ask");
                return;
            }

            // show typing...
            sendTypingAction(chatId);

            // call ChatGPT (blocking network call)
            String answer;
            try {
                answer = chatGPTClient.ask(prompt);
            } catch (IOException e) {
                log.error("ChatGPT API call failed for chatId={}: {}", chatId, e.getMessage());
                sendText(chatId, "Sorry, something went wrong while contacting ChatGPT.");
                return;
            }

            if (answer == null || answer.isBlank()) {
                log.warn("Empty answer from ChatGPT for chatId={}", chatId);
                sendText(chatId, "ChatGPT returned an empty response.");
                return;
            }

            // send answer (split if too long)
            List<String> parts = splitToTelegramChunks(answer);
            for (String part : parts) {
                sendText(chatId, part);
            }

        } catch (Exception ex) {
            // catch-all to avoid bot crash on unexpected error
            log.error("Unexpected error in onUpdateReceived: {}", ex.getMessage(), ex);
        }
    }

    private void sendTypingAction(long chatId) {
        SendChatAction action = new SendChatAction();
        action.setChatId(String.valueOf(chatId));
        action.setAction(ActionType.TYPING);
        try {
            execute(action);
        } catch (TelegramApiException e) {
            log.warn("Error sending typing action to {}: {}", chatId, e.getMessage());
        }
    }

    /**
     * Rate limiting implementation:
     * - increments request counter per chat
     * - window resets every 60 seconds
     */
    private boolean isRateLimited(long chatId) {
        Instant now = Instant.now();
        userWindows.compute(chatId, (id, window) -> {
            if (window == null || Duration.between(window.windowStart, now).toSeconds() >= 60) {
                // new window
                return new UserWindow(now, 1);
            } else {
                // same window, increment
                return new UserWindow(window.windowStart, window.counter + 1);
            }
        });

        UserWindow current = userWindows.get(chatId);
        return current.counter > MAX_REQUESTS_PER_MIN;
    }

    /**
     * Send a text message safely (with logging & error handling).
     */
    private void sendText(long chatId, String text) {
        if (text == null) text = "";
        // Telegram requires chatId as string
        SendMessage msg = new SendMessage();
        msg.setChatId(String.valueOf(chatId));
        msg.setText(text);

        try {
            execute(msg);
            log.info("Sent message to {} ({} chars)", chatId, text.length());
        } catch (TelegramApiException e) {
            log.error("Error sending message to {}: {}", chatId, e.getMessage());
        }
    }

    /**
     * Splits long texts into Telegram-sized chunks without breaking words awkwardly.
     */
    private List<String> splitToTelegramChunks(String text) {
        List<String> parts = new ArrayList<>();
        if (text.length() <= TELEGRAM_MAX_MESSAGE_LENGTH) {
            parts.add(text);
            return parts;
        }

        int start = 0;
        while (start < text.length()) {
            int end = Math.min(start + TELEGRAM_MAX_MESSAGE_LENGTH, text.length());
            if (end < text.length()) {
                // try to break at last newline or space to avoid mid-word split
                int lastNewline = text.lastIndexOf('\n', end);
                int lastSpace = text.lastIndexOf(' ', end);
                int splitPos = Math.max(lastNewline, lastSpace);
                if (splitPos <= start) {
                    splitPos = end; // no good split point, hard split
                }
                parts.add(text.substring(start, splitPos).trim());
                start = splitPos;
            } else {
                parts.add(text.substring(start, end).trim());
                break;
            }
        }
        return parts;
    }

    private String truncateLog(String s, int max) {
        if (s == null) return "";
        return s.length() <= max ? s : s.substring(0, max) + "...";
    }

    @Override
    public String getBotUsername() {
        return botName != null ? botName : "";
    }

    @Override
    public String getBotToken() {
        return botToken;
    }

    private record UserWindow(Instant windowStart, int counter) {}
}

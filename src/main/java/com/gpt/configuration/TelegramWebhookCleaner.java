package com.gpt.configuration;

import jakarta.annotation.PostConstruct;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;


@Component
public class TelegramWebhookCleaner {

    @Value("${telegram.bot.token}")
    private String botToken;

    @PostConstruct
    public void deleteWebhook() {
        OkHttpClient client = new OkHttpClient();
        String url = "https://api.telegram.org/bot" + botToken + "/deleteWebhook";
        Request request = new Request.Builder()
                .url(url)
                .post(okhttp3.RequestBody.create(new byte[0]))
                .build();

        try (Response response = client.newCall(request).execute()) {
            System.out.println("Delete Webhook Response: " + response.body().string());
        } catch (Exception e) {
            System.err.println("Failed to delete webhook:");
            e.printStackTrace();
        }
    }
}

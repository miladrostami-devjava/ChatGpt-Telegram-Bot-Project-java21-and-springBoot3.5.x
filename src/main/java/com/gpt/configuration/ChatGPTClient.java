package com.gpt.configuration;

import okhttp3.*;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Proxy;
import java.util.concurrent.TimeUnit;

@Component
public class ChatGPTClient {

    @Value("${openai.api.key}")
    private String apiKey;

    // ⚙️ پیکربندی پروکسی (در صورت نیاز)
   // private final Proxy proxy = new Proxy(Proxy.Type.HTTP, new InetSocketAddress("127.0.0.1", 1080));
    //Proxy proxy = new Proxy(Proxy.Type.HTTP, new InetSocketAddress("127.0.0.1", 8080));



    private final OkHttpClient client;


    public ChatGPTClient(Proxy proxy){
        this.client = new OkHttpClient.Builder()
                .proxy(proxy)
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(60, TimeUnit.SECONDS)
                .writeTimeout(60, TimeUnit.SECONDS)
                .retryOnConnectionFailure(true)
                .build();
    }

    // ⚙️ ایجاد کلاینت HTTP با تنظیمات استاندارد
  /*  private final OkHttpClient client = new OkHttpClient.Builder()
            .proxy(proxy)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(60, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
            .build();*/

    // ⚙️ ثابت‌ها برای جلوگیری از تکرار
    private static final String API_URL = "https://openrouter.ai/api/v1/chat/completions";
    private static final MediaType JSON = MediaType.parse("application/json");

    /**
     * ارسال پیام به ChatGPT و دریافت پاسخ
     */
    public String ask(String prompt) throws IOException {

        // 🧠 ساختن بدنه درخواست
        JSONObject message = new JSONObject()
                .put("role", "user")
                .put("content", prompt);

        JSONObject requestBodyJson = new JSONObject()
                .put("model", "gpt-4o-mini")
                .append("messages", message);

        RequestBody body = RequestBody.create(requestBodyJson.toString(), JSON);

        // 🧠 ساختن درخواست HTTP
        Request request = new Request.Builder()
                .url(API_URL)
                .addHeader("Authorization", "Bearer " + apiKey)
                .addHeader("HTTP-Referer", "https://openrouter.ai")
                .addHeader("User-Agent", "Milad-TelegramBot/1.0")
                .post(body)
                .build();

        // 🧠 ارسال و تحلیل پاسخ
        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful() || response.body() == null) {
                throw new IOException("Failed: " + response.code() + " - " + response.message());
            }

            String responseBody = response.body().string();
            JSONObject jsonObject = new JSONObject(responseBody);

            return jsonObject
                    .getJSONArray("choices")
                    .getJSONObject(0)
                    .getJSONObject("message")
                    .getString("content")
                    .trim();
        }
    }
}

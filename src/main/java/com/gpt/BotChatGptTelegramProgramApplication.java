package com.gpt;

import com.gpt.configuration.ChatGPTTelegramBot;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.AutoConfigurationPackage;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;
import org.telegram.telegrambots.meta.TelegramBotsApi;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.updatesreceivers.DefaultBotSession;

@SpringBootApplication
@AutoConfigurationPackage
public class BotChatGptTelegramProgramApplication {

    public static void main(String[] args) {
        //SpringApplication.run(BotChatGptTelegramProgramApplication.class, args);
        ConfigurableApplicationContext context = new SpringApplicationBuilder(BotChatGptTelegramProgramApplication.class)
                .run(args);

        try {

            TelegramBotsApi telegramBotsApi = new TelegramBotsApi(DefaultBotSession.class);
            ChatGPTTelegramBot chatGPTTelegramBot = context.getBean(ChatGPTTelegramBot.class);

            telegramBotsApi.registerBot(chatGPTTelegramBot);
            System.err.println("TelegramBotApi initialized successfully");


        } catch (TelegramApiException e) {
            System.err.println("TelegramBotApi initialization failed:" + e.getMessage());
        }


    }

}

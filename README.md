
# ChatGpt Telegram Bot

A Telegram bot powered by Java and Spring Boot that integrates with the OpenAI GPT model to provide conversational AI capabilities. This bot demonstrates advanced Telegram bot features including webhook management, proxy support, and reactive programming concepts.

---

## Table of Contents

- [Features](#features)
- [Requirements](#requirements)
- [Installation](#installation)
- [Configuration](#configuration)
- [Running the Bot](#running-the-bot)
- [Webhook Management](#webhook-management)
- [Proxy / Psiphon Support](#proxy--psiphon-support)
- [Troubleshooting](#troubleshooting)
- [Project Structure](#project-structure)
- [License](#license)

---

## Features

- Responds to Telegram messages using OpenAI GPT.
- Supports both polling and webhook mode.
- Automatic cleanup of old Telegram webhooks on startup.
- Supports proxy configurations (e.g., Psiphon).
- Easy configuration through `application.properties`.
- Built with Java 21 and Spring Boot 3.x.

---

## Requirements

- Java 21+
- Maven or Gradle
- Telegram Bot Token ([Get one from BotFather](https://core.telegram.org/bots#6-botfather))
- Internet connection (direct or via proxy if needed)
- Optional: Psiphon or other SOCKS proxy for restricted networks.




## Configuration

Configure your bot token and bot name in src/main/resources/application.properties:
telegram.bot.name=ChatGpt_Milad1371_bot
telegram.bot.token=YOUR_BOT_TOKEN_HERE

### Optional: Configure proxy (for networks with restricted access, e.g., Psiphon):

telegram.bot.proxy.host=127.0.0.1
telegram.bot.proxy.port=8080
telegram.bot.proxy.type=SOCKS
---
###  The bot will:

Initialize the Spring context.

Remove any old Telegram webhook automatically.

Start listening for updates either via webhook or polling.

###  Webhook Management

This project includes a TelegramWebhookCleaner class to automatically remove old webhooks on startup.
If your bot fails to delete the old webhook:

Check internet connectivity.

Ensure proxy settings are correct.

Verify the Telegram Bot Token is valid.

###  Proxy / Psiphon Support

If you are behind a network restriction:

Run Psiphon and set it to use a consistent local port (e.g., 8080).

Configure the same port in application.properties.

The bot will automatically use the proxy to communicate with Telegram servers.

###  Troubleshooting

Error: TelegramBotApi initialization failed: Error removing old webhook

Cause: Cannot connect to Telegram servers.

Solution: Ensure proxy settings or internet connection is correct.

###  Port conflicts (8080 or custom port)

Use netstat -ano | findstr :PORT to see which process is using the port.

Kill the conflicting process using:

taskkill /PID <PID> /F


### SOCKET TIMEOUT errors

Make sure your firewall or proxy allows outgoing connections to api.telegram.org.


-----

## Installation

1. Clone the repository:
```bash
git clone https://github.com/miladrostami-devjava/ChatGpt-Telegram-Bot-Project-java21-and-springBoot3.5.x.git
cd ChatGptTelegramBot



mvn clean install






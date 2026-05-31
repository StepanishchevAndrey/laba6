package ru.university.textbot;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.telegram.telegrambots.longpolling.TelegramBotsLongPollingApplication;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import ru.university.textbot.config.BotConfig;

public class TextBotApplication {

    private static final Logger logger = LoggerFactory.getLogger(TextBotApplication.class);

    public static void main(String[] args) {
        // Включаем поддержку TLS
        System.setProperty("https.protocols", "TLSv1.2,TLSv1.3");
        System.setProperty("jdk.tls.client.protocols", "TLSv1.2,TLSv1.3");

        TextProcessorBot bot = new TextProcessorBot();

        try (TelegramBotsLongPollingApplication app = new TelegramBotsLongPollingApplication()) {
            app.registerBot(BotConfig.BOT_TOKEN, bot);
            logger.info("Бот викторины «Хронологический дуэт» успешно запущен!");
            logger.info("Имя бота: @{}", BotConfig.BOT_USERNAME);
            logger.info("Ожидание команд...");
            logger.info("Доступные команды: /start, /help, /quiz, /stop, /stats");
            logger.info("Для остановки нажмите Ctrl+C");

            Thread.currentThread().join();

        } catch (TelegramApiException e) {
            logger.error("❌ Ошибка Telegram API: {}", e.getMessage(), e);
        } catch (InterruptedException e) {
            logger.info("👋 Бот остановлен");
            Thread.currentThread().interrupt();
        } catch (Exception e) {
            logger.error("❌ Неожиданная ошибка: {}", e.getMessage(), e);
        }
    }
}
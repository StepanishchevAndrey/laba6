package ru.university.textbot;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.telegram.telegrambots.client.okhttp.OkHttpTelegramClient;
import org.telegram.telegrambots.longpolling.util.LongPollingSingleThreadUpdateConsumer;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;
import ru.university.textbot.config.BotConfig;
import ru.university.textbot.quiz.*;

import okhttp3.OkHttpClient;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

public class TextProcessorBot implements LongPollingSingleThreadUpdateConsumer {

    private static final Logger logger = LoggerFactory.getLogger(TextProcessorBot.class);
    private final TelegramClient telegramClient;
    private final SessionManager sessionManager;
    private final Map<String, Integer> historicalEvents;

    public TextProcessorBot() {
        System.setProperty("socksProxyHost", "127.0.0.1");
        System.setProperty("socksProxyPort", "10808");

        OkHttpClient okHttpClient = new OkHttpClient.Builder()
                .connectTimeout(60, TimeUnit.SECONDS)
                .readTimeout(60, TimeUnit.SECONDS)
                .writeTimeout(60, TimeUnit.SECONDS)
                .build();

        this.telegramClient = new OkHttpTelegramClient(okHttpClient, BotConfig.BOT_TOKEN);
        this.sessionManager = new SessionManager();

        historicalEvents = new HashMap<>();
        historicalEvents.put("Полёт Гагарина", 1961);
        historicalEvents.put("Первая мировая война", 1914);
        historicalEvents.put("Начало Второй мировой войны", 1939);
        historicalEvents.put("Октябрьская революция", 1917);
        historicalEvents.put("Наполеон стал императором", 1804);
        historicalEvents.put("Падение Берлинской стены", 1989);
        historicalEvents.put("Куликовская битва", 1380);
        historicalEvents.put("Основание Санкт-Петербурга", 1703);
        historicalEvents.put("Битва на реке Калке", 1223);
        historicalEvents.put("Ледовое побоище", 1242);
        historicalEvents.put("Стояние на Угре", 1480);
        historicalEvents.put("Восстание декабристов", 1825);
        historicalEvents.put("Начало Великой Отечественной войны", 1941);
        historicalEvents.put("Первый полёт человека в космос", 1961);
        historicalEvents.put("Открытие Америки Колумбом", 1492);

        logger.info("✅ Бот викторины «Хронологический дуэт» инициализирован");
        logger.info("📚 Загружено событий: {}", historicalEvents.size());
    }

    @Override
    public void consume(Update update) {
        if (update.hasMessage() && update.getMessage().hasText()) {
            String userMessage = update.getMessage().getText().trim();
            long chatId = update.getMessage().getChatId();
            long userId = update.getMessage().getFrom().getId();
            String userName = update.getMessage().getFrom().getFirstName();

            UserSession session = sessionManager.getSession(userId, userName);
            String response;

            // Обработка команд
            switch (userMessage) {
                case "/start":
                    response = "🎉 Привет, " + userName + "! Добро пожаловать в викторину **«Хронологический дуэт»**!\n\n" +
                            "📜 *Правила:*\n" +
                            "Я называю историческое событие — ты угадываешь год.\n" +
                            "За каждый правильный ответ +1 балл.\n" +
                            "Вопросы не повторяются в одной сессии.\n\n" +
                            "🎮 *Команды:*\n" +
                            "/quiz — начать викторину\n" +
                            "/stop — остановить викторину\n" +
                            "/stats — показать текущий счёт\n" +
                            "/help — справка по командам";
                    sendMessage(chatId, response);
                    return;

                case "/help":
                    response = "📖 *Справка*\n\n" +
                            "🔹 *Как играть:*\n" +
                            "Я пишу: `Полёт Гагарина`\n" +
                            "Ты отвечаешь: `1961`\n\n" +
                            "🔹 *Команды:*\n" +
                            "/quiz — начать новый раунд\n" +
                            "/stop — завершить текущую викторину\n" +
                            "/stats — показать счёт\n" +
                            "/start — приветствие\n" +
                            "/help — эта справка\n\n" +
                            "💡 *Подсказка:* Вопросы не повторяются, пока не пройдёшь все!";
                    sendMessage(chatId, response);
                    return;

                case "/quiz":
                    if (session.isQuizActive()) {
                        response = "⚠️ Викторина уже идёт!\n" +
                                "Текущий вопрос: *" + session.getCurrentQuestion() + "*\n" +
                                "Введи год или используй /stop чтобы начать заново.";
                    } else {
                        QuizGame newGame = new QuizGame(historicalEvents);
                        newGame.start();
                        session.setQuizGame(newGame);
                        String firstQuestion = newGame.getNextQuestion();
                        if (firstQuestion == null) {
                            response = "❌ Нет доступных вопросов. Попробуй позже.";
                            session.endQuiz();
                        } else {
                            session.setCurrentQuestion(firstQuestion);
                            response = "🎲 *Начинаем викторину!*\n\n" +
                                    "Всего вопросов: " + newGame.getTotalQuestions() + "\n\n" +
                                    "📜 *Вопрос 1:*\n" +
                                    "В каком году произошло событие?\n" +
                                    "❓ *" + firstQuestion + "*";
                        }
                    }
                    sendMessage(chatId, response);
                    return;

                case "/stop":
                    if (session.isQuizActive()) {
                        QuizGame game = session.getQuizGame();
                        int finalScore = game.getScore();
                        response = "🛑 *Викторина остановлена*\n" +
                                "Твой итоговый счёт: " + finalScore + "\n" +
                                "Начать заново можно командой /quiz";
                        session.endQuiz();
                    } else {
                        response = "❌ Викторина не активна. Начни с /quiz";
                    }
                    sendMessage(chatId, response);
                    return;

                case "/stats":
                    if (session.isQuizActive()) {
                        QuizGame game = session.getQuizGame();
                        int score = game.getScore();
                        int asked = game.getAskedCount();
                        int total = game.getTotalQuestions();
                        response = "📊 *Твоя статистика*\n\n" +
                                "🎯 Текущий счёт: *" + score + "*\n" +
                                "❓ Осталось вопросов: " + (total - asked) + " из " + total + "\n" +
                                "✅ Ответов: " + asked;
                    } else {
                        response = "📊 Нет активной викторины.\nНачни игру командой /quiz";
                    }
                    sendMessage(chatId, response);
                    return;
            }

            // Обработка ответа во время активной викторины
            if (session.isQuizActive() && session.getCurrentQuestion() != null) {
                QuizGame quiz = session.getQuizGame();
                String currentEvent = session.getCurrentQuestion();
                String result = quiz.processAnswer(currentEvent, userMessage);
                sendMessage(chatId, result);

                // Следующий вопрос
                String nextEvent = quiz.getNextQuestion();
                if (nextEvent == null) {
                    int finalScore = quiz.getScore();
                    int total = quiz.getTotalQuestions();
                    sendMessage(chatId, "🏆 *Викторина завершена!*\n\n" +
                            "Ты ответил на *" + finalScore + "* из *" + total + "* вопросов.\n" +
                            "Итоговый результат: " + (finalScore * 100 / total) + "%\n\n" +
                            "Начать новую игру: /quiz");
                    session.endQuiz();
                } else {
                    session.setCurrentQuestion(nextEvent);
                    sendMessage(chatId, "📜 *Следующий вопрос:*\n❓ " + nextEvent);
                }
            } else if (!userMessage.startsWith("/")) {
                // Если викторина не активна, а пользователь пишет текст
                sendMessage(chatId, "❓ Викторина не активна. Используй /start или /help");
            }
        }
    }

    private void sendMessage(long chatId, String text) {
        SendMessage message = SendMessage.builder()
                .chatId(chatId)
                .text(text)
                .parseMode("Markdown")
                .build();
        try {
            telegramClient.execute(message);
        } catch (TelegramApiException e) {
            logger.error("❌ Ошибка отправки сообщения: {}", e.getMessage());
        }
    }
}
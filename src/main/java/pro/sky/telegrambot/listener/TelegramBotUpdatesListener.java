package pro.sky.telegrambot.listener;

import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.UpdatesListener;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.SendMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import pro.sky.telegrambot.service.DateTimeParserService;
import pro.sky.telegrambot.service.NotificationTaskService;

import javax.annotation.PostConstruct;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class TelegramBotUpdatesListener implements UpdatesListener {

    private Logger logger = LoggerFactory.getLogger(TelegramBotUpdatesListener.class);

    @Autowired
    private TelegramBot telegramBot;

    @Autowired
    private DateTimeParserService dateTimeParserService;

    @Autowired
    private NotificationTaskService notificationTaskService;

    @PostConstruct
    public void init() {
        telegramBot.setUpdatesListener(this);
    }

    @Override
    public int process(List<Update> updates) {
        updates.forEach(update -> {
            logger.info("Processing update: {}", update);

            if (update.message() != null && update.message().text() != null) {
                String messageText = update.message().text();
                Long chatId = update.message().chat().id();

                if ("/start".equals(messageText)) {
                    sendWelcomeMessage(chatId);
                } else {
                    processReminderMessage(chatId, messageText);
                }
            }
        });
        return UpdatesListener.CONFIRMED_UPDATES_ALL;
    }

    private void processReminderMessage(Long chatId, String messageText) {
        DateTimeParserService.ParsedMessage parsedMessage = dateTimeParserService.parseMessage(messageText);

        if (parsedMessage != null) {
            notificationTaskService.saveNotification(chatId, parsedMessage.getMessage(), parsedMessage.getDateTime());

            String response = "Напоминание создано!\n" +
                    "Дата и время: " + parsedMessage.getDateTime() + "\n" +
                    "Текст: " + parsedMessage.getMessage();

            sendMessage(chatId, response);
            logger.info("Created reminder for chat {}: {}", chatId, parsedMessage);
        } else {
            // Если сообщение не распознано как напоминание
            String helpText = "Для создания напоминания отправьте сообщение в формате:\n" +
                    "dd.MM.yyyy HH:mm Текст напоминания\n\n" +
                    "Пример: 01.01.2023 20:00 Сделать домашнюю работу";

            sendMessage(chatId, helpText);
        }
    }

    private void sendWelcomeMessage(Long chatId) {
        String welcomeText = "Привет! Я бот для напоминаний.\n\n" +
                "Чтобы создать напоминание, отправьте сообщение в формате:\n" +
                "dd.MM.yyyy HH:mm Текст напоминания\n\n" +
                "Пример: 01.01.2023 20:00 Поздравить друга с днем рождения";

        sendMessage(chatId, welcomeText);
    }

    private void sendMessage(Long chatId, String text) {
        SendMessage message = new SendMessage(chatId, text);
        telegramBot.execute(message);
        logger.info("Sent message to chat {}: {}", chatId, text);
    }
}

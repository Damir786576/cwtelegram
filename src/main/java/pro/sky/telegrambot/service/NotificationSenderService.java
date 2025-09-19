package pro.sky.telegrambot.service;

import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.request.SendMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import pro.sky.telegrambot.model.NotificationTask;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class NotificationSenderService {

    private static final Logger logger = LoggerFactory.getLogger(NotificationSenderService.class);

    @Autowired
    private TelegramBot telegramBot;

    @Autowired
    private NotificationTaskService notificationTaskService;

    // Проверяем каждую минуту
    @Scheduled(fixedRate = 60000)
    public void sendDueNotifications() {
        LocalDateTime now = LocalDateTime.now();
        logger.info("Checking for notifications due at {}", now);

        // Получаем все задачи, которые нужно отправить
        List<NotificationTask> dueTasks = notificationTaskService.findDueNotifications(now);

        for (NotificationTask task : dueTasks) {
            try {
                SendMessage message = new SendMessage(task.getChatId(), "Напоминание: " + task.getMessageText());
                telegramBot.execute(message);
                logger.info("Sent notification to chat {}: {}", task.getChatId(), task.getMessageText());

                task.setIsSent(true);
                notificationTaskService.save(task);
                logger.info("Updated notification task {} as sent", task.getId());
            } catch (Exception e) {
                logger.error("Failed to send notification for task {}: {}", task.getId(), e.getMessage());
            }
        }
    }
}
package pro.sky.telegrambot.service;

import org.springframework.stereotype.Service;
import pro.sky.telegrambot.model.NotificationTask;
import pro.sky.telegrambot.repository.NotificationTaskRepository;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class NotificationTaskService {

    private final NotificationTaskRepository repository;

    public NotificationTaskService(NotificationTaskRepository repository) {
        this.repository = repository;
    }

    public NotificationTask saveNotification(Long chatId, String messageText, LocalDateTime notificationDateTime) {
        NotificationTask task = new NotificationTask(chatId, messageText, notificationDateTime);
        return repository.save(task);
    }

    public List<NotificationTask> findDueNotifications(LocalDateTime dateTime) {
        return repository.findByNotificationDateTimeLessThanEqualAndIsSentFalse(dateTime);
    }

    public List<NotificationTask> findByChatId(Long chatId) {
        return repository.findByChatId(chatId);
    }

    public List<NotificationTask> getAllNotifications() {
        return repository.findAll();
    }

    public NotificationTask save(NotificationTask task) {
        return repository.save(task);
    }
}
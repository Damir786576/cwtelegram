package pro.sky.telegrambot.service;

import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class DateTimeParserService {

    // dd.MM.yyyy HH:mm, dd/MM/yyyy HH:mm, yyyy-MM-dd HH:mm
    private static final Pattern DATE_PATTERN = Pattern.compile(
            "(\\d{1,2}[./]\\d{1,2}[./]\\d{4} \\d{1,2}:\\d{2}|\\d{4}-\\d{2}-\\d{2} \\d{1,2}:\\d{2})"
    );

    // Форматтеры для различных форматов дат
    private static final DateTimeFormatter[] FORMATTERS = {
            DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm"),
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"),
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"),
            DateTimeFormatter.ofPattern("d.M.yyyy H:m"),
            DateTimeFormatter.ofPattern("d/M/yyyy H:m")
    };

    public ParsedMessage parseMessage(String text) {
        Matcher matcher = DATE_PATTERN.matcher(text);

        if (matcher.find()) {
            String dateTimeString = matcher.group(1);
            String messageText = text.replace(dateTimeString, "").trim();

            LocalDateTime dateTime = parseDateTime(dateTimeString);

            if (dateTime != null && !messageText.isEmpty()) {
                return new ParsedMessage(dateTime, messageText);
            }
        }

        return null;
    }

    private LocalDateTime parseDateTime(String dateTimeString) {
        for (DateTimeFormatter formatter : FORMATTERS) {
            try {
                return LocalDateTime.parse(dateTimeString, formatter);
            } catch (DateTimeParseException e) {
            }
        }
        return null;
    }

    public static class ParsedMessage {
        private final LocalDateTime dateTime;
        private final String message;

        public ParsedMessage(LocalDateTime dateTime, String message) {
            this.dateTime = dateTime;
            this.message = message;
        }

        public LocalDateTime getDateTime() {
            return dateTime;
        }

        public String getMessage() {
            return message;
        }
    }
}
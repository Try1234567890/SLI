package com.github.sjl.loggers;

import com.github.utilities.identifier.Identifier;
import com.github.utilities.options.IOption;
import com.github.utilities.options.Option;
import com.github.utilities.options.Options;
import com.github.utilities.options.StringOption;
import com.github.utilities.preconditions.Preconditions;

import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.util.Collections;
import java.util.Map;

public class LoggerConfiguration implements Options {
    private static final DateTimeFormatter DEFAULT_DATETIME_FORMAT = new DateTimeFormatterBuilder()
            .appendLiteral("HH:mm:ss.SSS")
            .toFormatter();
    private final StringOption LOG_PATTERN = new StringOption(
            "[level_color][[datetime]] [[level_prefix] - [logger_name]/#[thread_name]] [message]"
    );
    private final StringOption OPEN_PLACEHOLDER_DELIMITER = new StringOption("{{");
    private final StringOption CLOSE_PLACEHOLDER_DELIMITER = new StringOption("}}");
    private final Option<DateTimeFormatter> DATE_TIME_FORMAT = new Option<>(
            new DateTimeFormatterBuilder()
                    .appendLiteral("HH:mm:ss.SSS")
                    .toFormatter()
    );

    public String getOpenPlaceholderDelimiter() {
        return OPEN_PLACEHOLDER_DELIMITER.get();
    }

    public LoggerConfiguration withOpenPlaceholderDelimiter(String openPlaceholderDelimiter) {
        OPEN_PLACEHOLDER_DELIMITER.set(Preconditions.notNullArgument(openPlaceholderDelimiter, "openPlaceholderDelimiter"));
        return this;
    }

    public String getClosePlaceholderDelimiter() {
        return CLOSE_PLACEHOLDER_DELIMITER.get();
    }

    public LoggerConfiguration withClosePlaceholderDelimiter(String closePlaceholderDelimiter) {
        CLOSE_PLACEHOLDER_DELIMITER.set(Preconditions.notNullArgument(closePlaceholderDelimiter, "closePlaceholderDelimiter"));
        return this;
    }

    public String getLogPattern() {
        return LOG_PATTERN.get();
    }

    public LoggerConfiguration withLogPattern(String logPattern) {
        LOG_PATTERN.set(Preconditions.notNullArgument(logPattern, "logPattern"));
        return this;
    }

    public DateTimeFormatter getDateTimeFormatter() {
        return Preconditions.notNullWithDefault(DATE_TIME_FORMAT.get(), () -> {
            this.DATE_TIME_FORMAT.set(DEFAULT_DATETIME_FORMAT);
            return DEFAULT_DATETIME_FORMAT;
        });
    }

    public LoggerConfiguration withDateTimeFormatter(DateTimeFormatter dateTimeFormatter) {
        DATE_TIME_FORMAT.set(dateTimeFormatter);
        return this;
    }

    @Override
    public Map<Identifier, IOption<?>> options() {
        try {
            return Options.retrieve("logger", this, String::toLowerCase);
        } catch (Exception _) {
            return Collections.emptyMap();
        }
    }
}

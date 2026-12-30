package com.github.sjl.loggers.log;

import com.github.sjl.loggers.Logger;
import com.github.sjl.loggers.LoggerConfiguration;
import com.github.sjl.loggers.levels.LoggerLevel;
import com.github.sjl.loggers.log.managers.ColorManager;
import com.github.sjl.loggers.log.managers.PlaceholderManager;
import com.github.utilities.ExceptionsUtils;
import com.github.utilities.preconditions.Preconditions;

import java.time.ZonedDateTime;

public abstract class GenericLog {
    private final ZonedDateTime dateTime;
    private final LoggerLevel level;
    private Throwable throwable;
    private String pattern;

    public GenericLog(LoggerLevel level) {
        this.dateTime = ZonedDateTime.now();
        this.level = Preconditions.notNullArgument(level, "level");
    }

    public String getPattern() {
        return pattern;
    }

    public GenericLog setPattern(String pattern) {
        this.pattern = Preconditions.notNullWithDefault(pattern, () -> level.getLogger().getOptions().getLogPattern());
        return this;
    }

    public ZonedDateTime getDateTime() {
        return dateTime;
    }

    public String getDateTimeAsString() {
        return getLoggerConfiguration().getDateTimeFormatter().format(getDateTime());
    }

    public LoggerLevel getLevel() {
        return level;
    }

    public Logger getLogger() {
        return level.getLogger();
    }

    public LoggerConfiguration getLoggerConfiguration() {
        return getLogger().getOptions();
    }

    public Throwable getThrowable() {
        return throwable;
    }

    public GenericLog setThrowable(Throwable throwable) {
        this.throwable = throwable;
        return this;
    }

    public GenericLog newThrowable(Throwable throwable) {
        if (this.throwable == null) {
            this.throwable = throwable;
            return this;
        }
        if (this.throwable.getCause() == null) {
            this.throwable.initCause(throwable);
            return this;
        }
        this.throwable.addSuppressed(throwable);
        return this;
    }

    public final String getMessage() {
        return insertThrowable(
                ColorManager.interpolate(
                        PlaceholderManager.interpolate(getPattern(), this)
                )
        );
    }

    protected abstract String message();

    protected String insertThrowable(String message) {
        if (throwable != null) {
            return message + "\n" + ExceptionsUtils.toString(throwable);
        }
        return message;
    }

}

package com.github.sjl.loggers;

import com.github.utilities.registries.Registry;

public class LoggerProvider extends Registry<String, Logger> {

    private LoggerProvider() {
    }

    private static class Holder {
        private static final LoggerProvider INSTANCE = new LoggerProvider();
    }

    private static LoggerProvider inst() {
        return Holder.INSTANCE;
    }

    public static Logger getLogger(String name) {
        return inst().getValue(name).orElseGet(() -> new BaseLogger(name));
    }

    public static Logger getLogger(Class<?> cls) {
        return getLogger(cls.getName());
    }
}

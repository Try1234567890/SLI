package com.github.sjl.handlers;

import com.github.sjl.handlers.stream.ConsoleWriter;
import com.github.sjl.loggers.Logger;
import com.github.sjl.loggers.LoggerProvider;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.Set;

public class LoggerTests {

    @Test
    public void createANewDefaultLoggerTest() {
        Logger logger = TestsCommon.ensureNotThrows(() -> LoggerProvider.getLogger("NewLoggerTest"));
        Assertions.assertNotNull(logger);
        Assertions.assertEquals("NewLoggerTest", logger.getName());
        Assertions.assertEquals(Set.of(ConsoleWriter.get()), logger.getHandlers());
    }

    @Test
    public void logAMessageToConsole() {
        Logger logger = TestsCommon.ensureNotThrows(() -> LoggerProvider.getLogger("Tests"));
        Assertions.assertNotNull(logger);

        logger.error("This is an error message");
        logger.error("This is another error message");
        logger.warn("This is a warn message");
    }
}
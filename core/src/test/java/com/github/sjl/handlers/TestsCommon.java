package com.github.sjl.handlers;

import org.junit.jupiter.api.Assertions;

public class TestsCommon {

    public TestsCommon() throws InstantiationError {
        throw new InstantiationError("TestsCommon is not instantiable");
    }

    public static <T> T ensureNotThrows(Supplier<T> supplier) {
        try {
            return supplier.get();
        } catch (Throwable e) {
            Assertions.fail(e);
            return null;
        }
    }


    public interface Supplier<T> {

        T get() throws Throwable;

    }
}

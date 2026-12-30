package com.github.sjl.loggers.log.managers;

import com.github.jsf.dynamic_placeholders.phases.Formatter;
import com.github.jsf.scanners.beans.IndexedComponent;
import com.github.jsf.scanners.delimiters.Delimiter;
import com.github.jsf.scanners.impls.DelimiterScanner;
import com.github.jsf.text.Text;
import com.github.sjl.loggers.log.GenericLog;

import java.util.List;
import java.util.Map;
import java.util.function.Function;

public class PlaceholderManager {
    public static final Delimiter DELIMITER = Delimiter.of("[", "]");
    private static final Map<String, Function<GenericLog, String>> placeholders = Map.ofEntries(
            Map.entry("datetime", GenericLog::getDateTimeAsString),
            Map.entry("message", GenericLog::getMessage),
            Map.entry("logger_name", log -> log.getLevel().getLogger().getName()),
            Map.entry("level_prefix", log -> log.getLevel().getPrefix()),
            Map.entry("level_color", log -> log.getLevel().getColor().to24BitAnsi().getTextEscapeSequence())
    );

    private PlaceholderManager() throws InstantiationError {
        throw new InstantiationError("PlaceholderManager is not instantiable!");
    }

    public static String interpolate(String string, GenericLog log) {
        Text text = interpolateInternalPlaceholders(Text.of(string), log);
        return new Formatter(text).format().toString();
    }

    private static Text interpolateInternalPlaceholders(Text text, GenericLog log) {
        StringBuilder builder = new StringBuilder(text);
        List<IndexedComponent> components = new DelimiterScanner(text, DELIMITER).scanAll();

        for (IndexedComponent component : components) {
            String content = component.getComponent().substring(1, component.getComponent().length() - 1);

            for (Map.Entry<String, Function<GenericLog, String>> entry : placeholders.entrySet()) {
                String key = entry.getKey();
                if (content.equalsIgnoreCase(key)) {
                    String value = entry.getValue().apply(log);
                    builder.replace(component.start(), component.end(), value);
                }
            }

        }

        return Text.of(builder);
    }
}

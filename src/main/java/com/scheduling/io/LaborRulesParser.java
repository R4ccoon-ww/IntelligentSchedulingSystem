package com.scheduling.io;

import com.scheduling.domain.LaborRules;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/**
 * 解析 labor_rules.md（key=value 行）为 {@link LaborRules}。
 *
 * <p>缺失的键回退到默认值；非 key=value 的行（如空白行、Markdown 标题）忽略。</p>
 */
public class LaborRulesParser {

    private static final Map<String, String> DEFAULTS = Map.of(
            "max_daily_hours", "8",
            "max_weekly_hours", "40",
            "max_consecutive_days", "6",
            "min_rest_hours", "11",
            "min_rest_days_per_week", "1");

    public LaborRules parse(Path file) throws IOException {
        try (Reader reader = Files.newBufferedReader(file)) {
            return parse(reader);
        }
    }

    public LaborRules parse(Reader reader) throws IOException {
        Map<String, String> values = new HashMap<>(DEFAULTS);
        try (BufferedReader buffered = new BufferedReader(reader)) {
            String line;
            while ((line = buffered.readLine()) != null) {
                parseLine(line, values);
            }
        }
        return new LaborRules(
                Integer.parseInt(values.get("max_daily_hours")),
                Integer.parseInt(values.get("max_weekly_hours")),
                Integer.parseInt(values.get("max_consecutive_days")),
                Integer.parseInt(values.get("min_rest_hours")),
                Integer.parseInt(values.get("min_rest_days_per_week")));
    }

    private void parseLine(String line, Map<String, String> values) {
        String trimmed = line.trim();
        if (trimmed.isEmpty()) {
            return;
        }
        int eq = trimmed.indexOf('=');
        if (eq <= 0) {
            return;
        }
        String key = trimmed.substring(0, eq).trim();
        String value = trimmed.substring(eq + 1).trim();
        values.put(key, value);
    }
}

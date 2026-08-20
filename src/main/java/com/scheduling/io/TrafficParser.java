package com.scheduling.io;

import com.scheduling.domain.TrafficEntry;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * 解析 traffic.csv（含表头 date,timeBucket,count）为 {@link TrafficEntry} 列表。
 *
 * <p>使用 commons-csv，首行作为表头并跳过；解析失败时抛出异常（fail-fast）。</p>
 */
public class TrafficParser {

    private static final CSVFormat FORMAT = CSVFormat.DEFAULT.builder()
            .setHeader()
            .setSkipHeaderRecord(true)
            .build();

    public List<TrafficEntry> parse(Path file) throws IOException {
        try (Reader reader = Files.newBufferedReader(file)) {
            return parse(reader);
        }
    }

    public List<TrafficEntry> parse(Reader reader) throws IOException {
        List<TrafficEntry> entries = new ArrayList<>();
        try (CSVParser parser = FORMAT.parse(reader)) {
            for (CSVRecord record : parser) {
                entries.add(toTrafficEntry(record));
            }
        }
        return entries;
    }

    private TrafficEntry toTrafficEntry(CSVRecord record) {
        return new TrafficEntry(
                LocalDate.parse(record.get("date")),
                record.get("timeBucket"),
                Integer.parseInt(record.get("count")));
    }
}

package com.scheduling.validator;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * 输出写出器：将 {@link ValidationReport} 渲染为文本并写出。
 *
 * <p>文件内容为每行一条违规（violations.txt），随后附打分分解文本。</p>
 */
public class ViolationWriter {

    public String render(ValidationReport report) {
        StringBuilder sb = new StringBuilder();
        for (Violation violation : report.violations()) {
            sb.append(violation.toLine()).append('\n');
        }
        sb.append(report.breakdown().toText()).append('\n');
        return sb.toString();
    }

    public void write(ValidationReport report, Path target) throws IOException {
        Files.writeString(target, render(report), StandardCharsets.UTF_8);
    }
}

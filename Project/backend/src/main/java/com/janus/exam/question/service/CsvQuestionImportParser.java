package com.janus.exam.question.service;

import com.janus.exam.common.exception.BadRequestException;
import com.janus.exam.question.dto.OptionRequest;
import com.janus.exam.question.dto.QuestionRequest;
import com.janus.exam.question.entity.DifficultyLevel;
import com.janus.exam.question.entity.QuestionType;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Component;

/**
 * Parses and validates CSV question import files using standard Java 21 I/O.
 */
@Component
public class CsvQuestionImportParser {

    private static final List<String> EXPECTED_HEADERS = List.of(
            "title", "description", "questiontype", "subject", "topic",
            "difficulty", "marks", "negativemarks", "explanation",
            "options", "correctoptions", "tags"
    );

    public record ParsedRow(int rowNumber, String title, QuestionRequest request, String error) {
        public boolean isValid() {
            return error == null;
        }
    }

    public List<ParsedRow> parse(InputStream inputStream) {
        List<ParsedRow> rows = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
            String headerLine = reader.readLine();
            if (headerLine == null || headerLine.isBlank()) {
                throw new BadRequestException("CSV file is empty or missing headers");
            }
            // Strip UTF-8 BOM if present
            if (headerLine.startsWith("\uFEFF")) {
                headerLine = headerLine.substring(1);
            }
            validateHeader(parseCsvLine(headerLine));

            String line;
            int rowNumber = 1;
            while ((line = reader.readLine()) != null) {
                rowNumber++;
                if (line.isBlank()) {
                    continue;
                }
                rows.add(parseDataRow(rowNumber, line));
            }
        } catch (IOException ex) {
            throw new BadRequestException("Failed to read CSV file");
        }

        if (rows.isEmpty()) {
            throw new BadRequestException("CSV file contains headers but no question rows");
        }
        return rows;
    }

    private void validateHeader(List<String> headers) {
        if (headers.size() != EXPECTED_HEADERS.size()) {
            throw new BadRequestException(
                    "Invalid CSV header count. Expected columns: " + String.join(",", EXPECTED_HEADERS));
        }
        for (int i = 0; i < EXPECTED_HEADERS.size(); i++) {
            String actual = headers.get(i).trim().toLowerCase();
            if (!EXPECTED_HEADERS.get(i).equals(actual)) {
                throw new BadRequestException(
                        "Invalid CSV header at column " + (i + 1) + ": expected '" + EXPECTED_HEADERS.get(i) + "'");
            }
        }
    }

    private ParsedRow parseDataRow(int rowNumber, String line) {
        List<String> cols = parseCsvLine(line);
        String rawTitle = cols.isEmpty() ? "" : cols.get(0).trim();
        if (cols.size() != EXPECTED_HEADERS.size()) {
            return new ParsedRow(rowNumber, rawTitle, null,
                    "Expected " + EXPECTED_HEADERS.size() + " columns but found " + cols.size());
        }

        try {
            String title = cols.get(0).trim();
            String description = cols.get(1).trim();
            QuestionType questionType = parseEnum(QuestionType.class, cols.get(2), "questionType");
            String subject = cols.get(3).trim();
            String topic = cols.get(4).trim();
            DifficultyLevel difficulty = parseEnum(DifficultyLevel.class, cols.get(5), "difficulty");
            BigDecimal marks = parseDecimal(cols.get(6), "marks");
            BigDecimal negativeMarks = cols.get(7).isBlank()
                    ? BigDecimal.ZERO
                    : parseDecimal(cols.get(7), "negativeMarks");
            String explanation = cols.get(8).trim();

            List<String> rawOptions = splitPipe(cols.get(9));
            if (rawOptions.isEmpty()) {
                return new ParsedRow(rowNumber, title, null, "Options column must not be empty");
            }

            Set<Integer> correctIndexes = parseCorrectOptionIndexes(cols.get(10), rawOptions.size());
            List<OptionRequest> optionRequests = new ArrayList<>();
            for (int i = 0; i < rawOptions.size(); i++) {
                int order = i + 1;
                optionRequests.add(new OptionRequest(rawOptions.get(i), correctIndexes.contains(order), order));
            }

            Set<String> tags = new LinkedHashSet<>(splitPipe(cols.get(11)));
            QuestionRequest request = new QuestionRequest(
                    title, description, questionType, subject, topic,
                    difficulty, marks, negativeMarks, explanation, optionRequests, tags
            );
            return new ParsedRow(rowNumber, title, request, null);
        } catch (IllegalArgumentException ex) {
            return new ParsedRow(rowNumber, rawTitle, null, ex.getMessage());
        }
    }

    private <E extends Enum<E>> E parseEnum(Class<E> enumType, String raw, String field) {
        if (raw == null || raw.isBlank()) {
            throw new IllegalArgumentException(field + " is required");
        }
        try {
            return Enum.valueOf(enumType, raw.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Invalid " + field + ": " + raw.trim());
        }
    }

    private BigDecimal parseDecimal(String raw, String field) {
        if (raw == null || raw.isBlank()) {
            throw new IllegalArgumentException(field + " is required");
        }
        try {
            return new BigDecimal(raw.trim());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Invalid decimal for " + field + ": " + raw.trim());
        }
    }

    private Set<Integer> parseCorrectOptionIndexes(String raw, int optionCount) {
        List<String> tokens = splitPipe(raw);
        if (tokens.isEmpty()) {
            throw new IllegalArgumentException("correctOptions is required");
        }
        Set<Integer> indexes = new LinkedHashSet<>();
        for (String token : tokens) {
            try {
                int index = Integer.parseInt(token);
                if (index < 1 || index > optionCount) {
                    throw new IllegalArgumentException(
                            "correctOptions index " + index + " is out of range (1.." + optionCount + ")");
                }
                indexes.add(index);
            } catch (NumberFormatException ex) {
                throw new IllegalArgumentException("Invalid correctOptions index: " + token);
            }
        }
        return indexes;
    }

    private List<String> splitPipe(String raw) {
        if (raw == null || raw.isBlank()) {
            return List.of();
        }
        return Arrays.stream(raw.split("\\|"))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();
    }

    private List<String> parseCsvLine(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);
            if (ch == '"') {
                if (inQuotes && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    current.append('"');
                    i++;
                } else {
                    inQuotes = !inQuotes;
                }
            } else if (ch == ',' && !inQuotes) {
                fields.add(current.toString());
                current.setLength(0);
            } else {
                current.append(ch);
            }
        }
        fields.add(current.toString());
        return fields;
    }
}

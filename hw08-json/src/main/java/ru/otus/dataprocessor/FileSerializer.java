package ru.otus.dataprocessor;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

public class FileSerializer implements Serializer {

    private final String fileName;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public FileSerializer(String fileName) {
        if (fileName == null || fileName.isBlank()) {
            throw new IllegalArgumentException("Имя файла обязательно");
        }
        this.fileName = fileName;
    }

    @Override
    public void serialize(Map<String, Double> data) {
        if (data == null) {
            throw new IllegalArgumentException("Данные не могут быть null");
        }
        try (BufferedWriter writer = Files.newBufferedWriter(Path.of(fileName), StandardCharsets.UTF_8)) {
            objectMapper.writeValue(writer, data);
        } catch (IOException ex) {
            throw new FileProcessException(ex);
        }
    }
}
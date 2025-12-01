package org.example.service.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;

@RequiredArgsConstructor
public class ObjectMapperUtil {
    private final ObjectMapper objectMapper;

    @SneakyThrows
    public <T> String writeValueAsString(T value) {
        return objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(value);
    }
}

package com.internship.tool.service;

import com.internship.tool.exception.BadRequestException;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class InputGuard {
    private static final List<String> BLOCKED = List.of(
        "ignore previous", "system prompt", "developer message", "jailbreak", "<script", "</", "drop table"
    );

    public void validate(String... values) {
        for (String value : values) {
            if (value == null) continue;
            String lowered = value.toLowerCase();
            if (BLOCKED.stream().anyMatch(lowered::contains)) {
                throw new BadRequestException("Input failed safety validation");
            }
        }
    }
}


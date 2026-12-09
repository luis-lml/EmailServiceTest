package service;

import Model.User;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class UserCreator {

    private static final Pattern CREDENTIAL_PATTERN =
            Pattern.compile("(username|password)\\s*:\\s*\"(.+)\"");

    private UserCreator() {
    }

    public static User createValidUser() throws IOException {
        InputStream file = UserCreator.class.getResourceAsStream("/testdata/valid-user.csv");
        if (file == null) {
            throw new FileNotFoundException("No such file valid-user.csv");
        }
        Map<String, String> fields = new HashMap<>();
        try (var reader = new BufferedReader(new InputStreamReader(file, StandardCharsets.UTF_8))) {
            reader.lines()
                    .map(String::strip)
                    .filter(line -> !line.isEmpty())
                    .forEach(line -> addCredential(fields, line));
        }
        if (fields.size() != 2) {
            throw new IllegalArgumentException("Username and password are required");
        }
        return new User(fields.get("username"), fields.get("password"));
    }

    private static void addCredential(Map<String, String> fields, String line) {
        Matcher match = CREDENTIAL_PATTERN.matcher(line);
        if (!match.matches()) {
            throw new IllegalArgumentException("Invalid format in valid-user.csv");
        }
        String key = match.group(1);
        if (fields.putIfAbsent(key, match.group(2)) != null) {
            throw new IllegalArgumentException("Duplicate field: " + key);
        }
    }
}
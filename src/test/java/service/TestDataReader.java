package service;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class TestDataReader implements TestDataProvider {
    private final Properties properties = new Properties();
    private final String env;

    public TestDataReader() throws IOException {
        env = System.getProperty("env", "dev");

        if (!env.equals("dev") && !env.equals("qa")) {
            throw new IllegalArgumentException("Invalid environment: " + env);
        }
        try (InputStreamReader reader = new InputStreamReader(openTestData(), StandardCharsets.UTF_8)) {
            properties.load(reader);
        }
    }

    private InputStream openTestData() throws IOException {
        String secretFile = System.getenv("YAHOO_TEST_DATA_FILE");
        if (secretFile != null) {
            return Files.newInputStream(Path.of(secretFile));
        }
        String path = "/testdata/" + env + ".properties";
        InputStream inputFile = TestDataReader.class.getResourceAsStream(path);
        if (inputFile == null) {
            throw new IOException("Properties file not found: " + path);
        }
        return inputFile;
    }

    public String getTestData(String key) {
        if (key == null || key.isBlank()) {
            throw new IllegalArgumentException("Test data key must not be blank");
        }
        String value = properties.getProperty(env + "data." + key);
        if (value == null) {
            throw new IllegalArgumentException("Key not found in properties: " + key);
        }
        return value;
    }

}

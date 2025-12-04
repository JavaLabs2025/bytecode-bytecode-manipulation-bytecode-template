package org.example.misc;

import com.google.gson.Gson;
import org.example.consoler.Config;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class ConfigReader {
    private static final String DEFAULT_CONFIG_PATH = "config.json";
    private static final Gson gson = new Gson();

    public static Config readConfig() throws IOException {
        return readConfig(DEFAULT_CONFIG_PATH);
    }

    public static Config readConfig(String configPath) throws IOException {
        Path path = Paths.get(configPath);
        if (!Files.exists(path)) {
            throw new IOException("Config file not found: " + configPath);
        }
        
        String content = Files.readString(path);
        Config config = gson.fromJson(content, Config.class);
        
        if (config.getInputJar() == null || config.getOutputJson() == null) {
            throw new IOException("Config must contain 'inputJar' and 'outputJson' fields");
        }
        
        return config;
    }
}


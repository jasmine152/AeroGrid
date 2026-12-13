package aerogrid.utilities;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * Reads airport settings from data/aerogrid.cfg.
 */
public class ConfigReaderUtil {

    private final Map<String, String> configMap = new HashMap<>();

    public ConfigReaderUtil(String configFilePath) {
        loadConfig(configFilePath);
    }

    /**
     * Reads the config file line by line and stores each key-value pair.
     */
    public void loadConfig(String configFilePath) {
        File file = new File(configFilePath);
        if (!file.exists()) {
            return;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                // Skip empty lines and comment lines starting with '#'
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }

                String[] parts = line.split(" ");
                if (parts.length >= 2) {
                    String key = parts[0].toLowerCase();
                    String value = parts[1];
                    configMap.put(key, value);
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading config file: " + e.getMessage());
        }
    }

    public String getString(String key, String defaultValue) {
        return configMap.getOrDefault(key.toLowerCase(), defaultValue);
    }
}

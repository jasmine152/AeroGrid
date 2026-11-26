package aerogrid.utilities;

import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.io.StreamTokenizer;
import java.util.HashMap;
import java.util.Map;

/**
 * Configuration reader utility using Java StreamTokenizer.
 * Reads token-by-token configurations from data/aerogrid.cfg.
 * Demonstrates:
 * - StreamTokenizer 
 * - File Handling 
 */
public class ConfigReaderUtil {

    private final Map<String, String> configMap = new HashMap<>();

    public ConfigReaderUtil(String configFilePath) {
        loadConfigWithStreamTokenizer(configFilePath);
    }

    /**
     * Parses configuration file using StreamTokenizer to separate word tokens and numbers.
     */
    public void loadConfigWithStreamTokenizer(String configFilePath) {
        File file = new File(configFilePath);
        if (!file.exists()) {
            return;
        }

        try (FileReader reader = new FileReader(file)) {
            StreamTokenizer tokenizer = new StreamTokenizer(reader);

            // Configure StreamTokenizer settings
            tokenizer.commentChar('#');
            tokenizer.wordChars('_', '_');
            tokenizer.wordChars('-', '-');
            tokenizer.wordChars('.', '.');

            String currentKey = null;

            while (tokenizer.nextToken() != StreamTokenizer.TT_EOF) {
                if (tokenizer.ttype == StreamTokenizer.TT_WORD) {
                    if (currentKey == null) {
                        currentKey = tokenizer.sval.toLowerCase();
                    } else {
                        configMap.put(currentKey, tokenizer.sval);
                        currentKey = null; // Reset for next key-value pair
                    }
                } else if (tokenizer.ttype == StreamTokenizer.TT_NUMBER) {
                    if (currentKey != null) {
                        // Store numeric token value (cast to int if whole number)
                        double val = tokenizer.nval;
                        if (val == (long) val) {
                            configMap.put(currentKey, String.valueOf((long) val));
                        } else {
                            configMap.put(currentKey, String.valueOf(val));
                        }
                        currentKey = null;
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading config using StreamTokenizer: " + e.getMessage());
        }
    }

    public String getString(String key, String defaultValue) {
        return configMap.getOrDefault(key.toLowerCase(), defaultValue);
    }

    public int getInt(String key, int defaultValue) {
        try {
            String val = configMap.get(key.toLowerCase());
            return val != null ? Integer.parseInt(val) : defaultValue;
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    public void printConfigSummary() {
        System.out.println("Config Loaded via StreamTokenizer: " + configMap);
    }
}

package aerogrid.utilities;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

/**
 * Utility class for saving audit logs to a file.
 */
public class FileExportUtil {

    /**
     * Appends an audit log message to the given file using FileOutputStream.
     */
    public static boolean saveBinaryAuditLog(String logMessage, String binaryFilePath) {
        File file = new File(binaryFilePath);
        if (file.getParentFile() != null) {
            file.getParentFile().mkdirs();
        }

        try (FileOutputStream fos = new FileOutputStream(file, true)) {
            byte[] bytes = (logMessage + "\n").getBytes();
            fos.write(bytes);
            return true;
        } catch (IOException e) {
            System.err.println("Error writing audit log: " + e.getMessage());
            return false;
        }
    }
}

package com.example.javatcpjsonserverclient.util;

import java.io.Closeable;
import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class CloseableUtils {

    private CloseableUtils() {
    }

    public static void closeQuietly(Closeable closeable, Logger logger, String resourceName) {
        if (closeable == null) {
            return;
        }
        try {
            closeable.close();
        } catch (IOException exception) {
            logger.log(Level.WARNING, "event=resource_close_failed resource=" + resourceName, exception);
        }
    }
}

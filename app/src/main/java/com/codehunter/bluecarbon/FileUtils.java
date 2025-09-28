package com.codehunter.bluecarbon;

import android.content.Context;
import android.net.Uri;
import android.util.Log;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.UUID;

public class FileUtils {

    private static final String TAG = "FileUtils";

    /**
     * Gets a temporary file from a given content URI. This is the recommended
     * method for uploading files on modern Android (API 29+).
     *
     * @param context The application context.
     * @param uri The content URI of the file.
     * @return A temporary File object or null if the operation fails.
     */
    public static File getTempFileFromUri(Context context, Uri uri) {
        if (uri == null) {
            Log.e(TAG, "URI is null.");
            return null;
        }

        InputStream inputStream = null;
        OutputStream outputStream = null;
        File tempFile = null;

        try {
            // Get InputStream from the content URI
            inputStream = context.getContentResolver().openInputStream(uri);
            if (inputStream == null) {
                Log.e(TAG, "Failed to get InputStream from URI.");
                return null;
            }

            // Create a temporary file
            String fileName = UUID.randomUUID().toString(); // Use a unique name
            String mimeType = context.getContentResolver().getType(uri);
            String extension = mimeType != null && mimeType.contains("/") ? "." + mimeType.substring(mimeType.indexOf("/") + 1) : "";

            tempFile = File.createTempFile(fileName, extension, context.getCacheDir());
            tempFile.deleteOnExit(); // Ensure the file is deleted when the app exits

            // Copy the data from the InputStream to the temporary file
            outputStream = new FileOutputStream(tempFile);
            byte[] buffer = new byte[4096];
            int bytesRead;
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, bytesRead);
            }
            return tempFile;

        } catch (Exception e) {
            Log.e(TAG, "Error creating temporary file from URI: " + e.getMessage());
            e.printStackTrace();
            return null;
        } finally {
            // Close the streams
            try {
                if (inputStream != null) inputStream.close();
                if (outputStream != null) outputStream.close();
            } catch (Exception e) {
                // Ignore exceptions during stream closing
            }
        }
    }
}
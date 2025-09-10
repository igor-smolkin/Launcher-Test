package org.ataraxii.launcher.service;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;

public class DownloadService {

    private final HttpClient client = HttpClient.newHttpClient();

    public void downloadFile(String url, Path target, String expectedSha1, long expectedSize) {
        try {
            if (Files.exists(target)) {
                if (verifySha1(target, expectedSha1)) {
                    return;
                } else {
                    Files.delete(target);
                }
            }

            Files.createDirectories(target.getParent());

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .GET()
                    .build();

            client.send(request, HttpResponse.BodyHandlers.ofFile(target));

            if (expectedSha1 != null && !verifySha1(target, expectedSha1)) {
                throw new IOException("Checksum mismatch for " + target);
            }

            if (expectedSize > 0 && Files.size(target) != expectedSize) {
                throw new IOException("File size mismatch for " + target);
            }

        } catch (Exception e) {
            throw new RuntimeException("Error downloading " + url, e);
        }
    }

    public JsonObject downloadJson(String url, Path target) throws IOException, InterruptedException {
        Files.createDirectories(target.getParent());

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new IOException("Failed to download JSON: " + url);
        }

        Files.writeString(target, response.body());

        return JsonParser.parseString(response.body()).getAsJsonObject();
    }

    public boolean verifySha1(Path file, String expectedSha1) throws Exception {
        MessageDigest md = MessageDigest.getInstance("SHA-1");
        byte[] buf = Files.readAllBytes(file);
        byte[] hash = md.digest(buf);

        StringBuilder sb = new StringBuilder();

        for (byte b : hash) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString().equalsIgnoreCase(expectedSha1);
    }

    public JsonObject readJson(Path file) throws IOException {
        return JsonParser.parseReader(Files.newBufferedReader(file)).getAsJsonObject();
    }
}

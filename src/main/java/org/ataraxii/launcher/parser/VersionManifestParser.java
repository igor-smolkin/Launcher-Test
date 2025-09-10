package org.ataraxii.launcher.parser;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import lombok.RequiredArgsConstructor;
import org.ataraxii.launcher.service.DownloadService;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;

@RequiredArgsConstructor
public class VersionManifestParser {

    private static final String CACHE_DIR = "cache";
    private static final String MANIFEST_FILE = CACHE_DIR + "/version_manifest.json";
    private static final String MANIFEST_URL = "https://piston-meta.mojang.com/mc/game/version_manifest.json";

    private final DownloadService downloadService;
    private final Path cacheDir;

    public JsonObject getVersionManifest() throws IOException, InterruptedException {
        Path manifestPath = cacheDir.resolve(MANIFEST_FILE);

        if (Files.exists(manifestPath)) {
            downloadService.readJson(manifestPath);
        }

        Files.createDirectories(cacheDir);
        return downloadService.downloadJson(MANIFEST_URL, manifestPath);

    }

    public JsonObject getVersionJson(String versionId) throws IOException, InterruptedException {
        JsonObject manifest = getVersionManifest();
        String versionUrl = getVersionUrl(manifest, versionId);

        Path versionPath = cacheDir.resolve(versionId + ".json");

        if (Files.exists(versionPath)) {
            return downloadService.readJson(versionPath);
        }

        Files.createDirectories(cacheDir);
        return downloadService.downloadJson(versionUrl, versionPath);
    }

    private static String getVersionUrl(JsonObject manifest, String versionId) {
        JsonArray versions = manifest.getAsJsonArray("versions");

        for (JsonElement element : versions) {
            JsonObject obj = element.getAsJsonObject();
            if (obj.get("id").getAsString().equals(versionId)) {
                return obj.get("url").getAsString();
            }
        }
        throw new IllegalArgumentException("Версия " + versionId + " не найдена");
    }
}

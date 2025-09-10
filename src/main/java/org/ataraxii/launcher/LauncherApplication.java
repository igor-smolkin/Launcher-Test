package org.ataraxii.launcher;

import com.google.gson.JsonObject;
import org.ataraxii.launcher.parser.VersionManifestParser;
import org.ataraxii.launcher.parser.VersionParser;
import org.ataraxii.launcher.service.DownloadService;
import org.ataraxii.launcher.service.LibraryService;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Scanner;

//@SpringBootApplication
public class LauncherApplication {

    public static void main(String[] args) {
        try {
            Scanner sc = new Scanner(System.in);
            System.out.print("Введите версию: ");
            String versionId = sc.nextLine().trim();

            DownloadService downloadService = new DownloadService();

            Path gameDir = Path.of(".launcher");
            Files.createDirectories(gameDir);

            Path versionsDir = gameDir.resolve("versions");
            Path librariesDir = gameDir.resolve("libraries");
            Path assetsDir = gameDir.resolve("assets");

            VersionManifestParser manifestManager = new VersionManifestParser(downloadService, versionsDir);
            LibraryService libraryService = new LibraryService(downloadService, librariesDir);

            JsonObject versionJson = manifestManager.getVersionJson(versionId);
            VersionParser parser = new VersionParser(versionJson);

            libraryService.downloadLibraries(parser);

        } catch (Exception e) {
            System.out.println("error");
        }
    }
}

package org.ataraxii.launcher.service;

import org.ataraxii.launcher.dto.Library;
import org.ataraxii.launcher.parser.VersionParser;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class LibraryService {

    private final DownloadService downloader;
    private final Path librariesDir;

    public LibraryService(DownloadService downloader, Path librariesDir) {
        this.downloader = downloader;
        this.librariesDir = librariesDir;

        try {
            Files.createDirectories(librariesDir);
        } catch (IOException e) {
            throw new RuntimeException("Не удалось создать директорию для библиотек: " + librariesDir);
        }
    }

    public void downloadLibraries(VersionParser parser) {
        List<Library> libs = parser.getLibraries();

        for (Library lib : libs) {
            try {
                Path target = librariesDir.resolve(lib.getPath());

                downloader.downloadFile(
                        lib.getUrl(),
                        target,
                        lib.getSha1(),
                        lib.getSize()
                );

                System.out.println("Библиотека загружена: " + lib.getName());
            } catch (Exception e) {
                System.err.println("Ошибка загрузки библиотеки: " + lib.getName());
            }
        }
    }

    public boolean checkLibraries(VersionParser parser) {
        List<Library> libs = parser.getLibraries();

        for (Library lib : libs) {
            Path target = librariesDir.resolve(lib.getPath());
            if (!Files.exists(target)) {
                return false;
            }
        }
        return true;
    }
}

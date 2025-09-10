package org.ataraxii.launcher.parser;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import org.ataraxii.launcher.dto.AssetIndex;
import org.ataraxii.launcher.dto.AssetObject;
import org.ataraxii.launcher.dto.DownloadInfo;
import org.ataraxii.launcher.dto.Library;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class VersionParser {

    private final JsonObject versionJson;

    public VersionParser(JsonObject versionJson) {
        this.versionJson = versionJson;
    }

    public String getId() {
        return versionJson.get("id").getAsString();
    }

    public String getMainClass() {
        return versionJson.get("mainClass").getAsString();
    }

    public List<String> getJvmArguments() {
        List<String> args = new ArrayList<>();

        if (versionJson.has("arguments")) {
            JsonObject arguments = versionJson.getAsJsonObject("arguments");
            if (arguments.has("jvm")) {
                JsonArray jvmArgs = versionJson.getAsJsonArray("jvm");
                for (var el : jvmArgs) {
                    if (el.isJsonPrimitive()) {
                        args.add(el.getAsString());
                    }
                    // допилить проверку ОС по rules
                }
            }
        } else if (versionJson.has("minecraftArguments")) {
            args.add(versionJson.get("minecraftArguments").getAsString());
        }
        return args;
    }

    public List<String> getGameArguments() {
        List<String> args = new ArrayList<>();

        if (versionJson.has("arguments")) {
            JsonObject arguments = versionJson.getAsJsonObject("arguments");
            if (arguments.has("game")) {
                JsonArray gameArgs = arguments.getAsJsonArray("game");
                for (var el : gameArgs) {
                    if (el.isJsonPrimitive()) {
                        args.add(el.getAsString());
                    }
                }
            }
        }
        return args;
    }

    public List<Library> getLibraries() {
        List<Library> libs = new ArrayList<>();
        JsonArray libraries = versionJson.getAsJsonArray("libraries");

        for (var el : libraries) {
            JsonObject libObject = el.getAsJsonObject();
            String name = libObject.get("name").getAsString();

            if (libObject.has("downloads")) {
                JsonObject downloads = libObject.getAsJsonObject("downloads");
                if (downloads.has("artifact")) {
                    JsonObject artifact = downloads.getAsJsonObject("artifact");

                    libs.add(Library.builder()
                            .name(name)
                            .url(artifact.get("url").getAsString())
                            .path(artifact.get("path").getAsString())
                            .sha1(artifact.get("sha1").getAsString())
                            .size(artifact.get("size").getAsLong())
                            .build());
                }
            }
        }
        return libs;
    }

    public Map<String, DownloadInfo> getDownloads() {
        Map<String, DownloadInfo> downloads = new HashMap<>();

        if (!versionJson.has("downloads")) {
            return downloads;
        }

        JsonObject downloadsJson = versionJson.getAsJsonObject("downloads");

        for (String key : downloadsJson.keySet()) {
            JsonObject obj = downloadsJson.getAsJsonObject(key);

            downloads.put(key, DownloadInfo.builder()
                    .sha1(obj.get("sha1").getAsString())
                    .size(obj.get("size").getAsLong())
                    .url(obj.get("url").getAsString())
                    .build());
        }
        return downloads;
    }

    public AssetIndex getAssetIndex() {
        JsonObject assetIndex = versionJson.getAsJsonObject("assetIndex");
        if (assetIndex == null) return null;

        return AssetIndex.builder()
                .id(assetIndex.get("id").getAsString())
                .sha1(assetIndex.get("sha1").getAsString())
                .size(assetIndex.get("size").getAsLong())
                .totalSize(assetIndex.get("totalSize").getAsLong())
                .url(assetIndex.get("url").getAsString())
                .build();
    }

    public Map<String, AssetObject> parseAssets(JsonObject assetIndexJson) {
        Map<String, AssetObject> assets = new HashMap<>();

        if (!assetIndexJson.has("objects")) {
            return assets;
        }

        JsonObject objects = assetIndexJson.getAsJsonObject("objects");

        for (String key : objects.keySet()) {
            JsonObject obj = objects.getAsJsonObject(key);
            String hash = obj.get("hash").getAsString();
            long size = obj.get("size").getAsLong();

            String path = "assets/objects/" + hash.substring(0, 2) + "/" + hash;

            assets.put(key, AssetObject.builder()
                    .hash(hash)
                    .size(size)
                    .path(path)
                    .build());
        }
        return assets;
    }
}

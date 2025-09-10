package org.ataraxii.launcher.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AssetIndex {
    private String id;
    private String sha1;
    private long size;
    private long totalSize;
    private String url;
}

package org.ataraxii.launcher.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AssetObject {
    private String hash;
    private long size;
    private String path;
}

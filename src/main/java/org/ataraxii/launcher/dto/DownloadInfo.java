package org.ataraxii.launcher.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class DownloadInfo {
    private String sha1;
    private long size;
    private String url;
}

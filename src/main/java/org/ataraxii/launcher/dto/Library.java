package org.ataraxii.launcher.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class Library {
    private String name;
    private String url;
    private String path;
    private String sha1;
    private long size;
}

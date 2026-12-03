package com.loopers.application.upload;

public class UploadInfo {
    public record Prepared(String assetId, String uploadUrl, long uploadExpiresInSeconds) {
    }

    public record Completed(String assetId, String status, String contentType, long sizeBytes) {
    }
}

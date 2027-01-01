
package com.careerpilot.ai.dto;

public class DocumentUploadResponseDto {

    private String documentId;
    private String fileName;
    private int totalChunks;
    private String status;
    private String message;

    public DocumentUploadResponseDto() {
    }

    public DocumentUploadResponseDto(
            String documentId,
            String fileName,
            int totalChunks,
            String status,
            String message) {

        this.documentId = documentId;
        this.fileName = fileName;
        this.totalChunks = totalChunks;
        this.status = status;
        this.message = message;
    }

    public String getDocumentId() {
        return documentId;
    }

    public void setDocumentId(String documentId) {
        this.documentId = documentId;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public int getTotalChunks() {
        return totalChunks;
    }

    public void setTotalChunks(int totalChunks) {
        this.totalChunks = totalChunks;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}

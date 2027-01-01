package com.careerpilot.ai.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.careerpilot.ai.dto.DocumentUploadResponseDto;

@Service
public class DocumentIngestionService {

    private final ResumeTextExtractionService textExtractionService;
    private final DocumentChunkingService chunkingService;
    private final VectorStore vectorStore;

    public DocumentIngestionService(
            ResumeTextExtractionService textExtractionService,
            DocumentChunkingService chunkingService,
            VectorStore vectorStore) {

        this.textExtractionService = textExtractionService;
        this.chunkingService = chunkingService;
        this.vectorStore = vectorStore;
    }

    public DocumentUploadResponseDto ingestDocument(MultipartFile file)
            throws Exception {

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Please upload a PDF file");
        }

        String fileName = file.getOriginalFilename();

        if (fileName == null ||
                !fileName.toLowerCase().endsWith(".pdf")) {
            throw new IllegalArgumentException("Only PDF files are supported");
        }

        // Step 1: Extract text from PDF
        String extractedText = textExtractionService.extractText(file);

        if (extractedText == null || extractedText.isBlank()) {
            throw new IllegalArgumentException(
                    "No readable text found in the uploaded PDF");
        }

        // Step 2: Split text into chunks
        List<String> chunks = chunkingService.splitIntoChunks(extractedText);

        if (chunks.isEmpty()) {
            throw new IllegalArgumentException(
                    "Unable to create document chunks");
        }

        // Step 3: Generate unique document ID
        String documentId = UUID.randomUUID().toString();

        // Step 4: Create Spring AI Documents with metadata
        List<Document> documents = new ArrayList<>();

        for (int i = 0; i < chunks.size(); i++) {

            Map<String, Object> metadata = new HashMap<>();

            metadata.put("documentId", documentId);
            metadata.put("fileName", fileName);
            metadata.put("chunkIndex", i);
            metadata.put("category", "CAREER_KNOWLEDGE");
            metadata.put("visibility", "PUBLIC");

            Document document = Document.builder()
                    .text(chunks.get(i))
                    .metadata(metadata)
                    .build();

            documents.add(document);
        }

        // Step 5: Store chunks and generate embeddings
        vectorStore.add(documents);

        // Step 6: Return response
        return new DocumentUploadResponseDto(
                documentId,
                fileName,
                chunks.size(),
                "SUCCESS",
                "Document uploaded and indexed successfully");
    }
}
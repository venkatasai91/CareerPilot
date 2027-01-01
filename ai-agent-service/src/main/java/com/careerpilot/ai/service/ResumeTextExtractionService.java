
package com.careerpilot.ai.service;

import java.io.IOException;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class ResumeTextExtractionService {

    public String extractText(MultipartFile file) {

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException(
                    "Please upload a valid PDF file");
        }

        try (PDDocument document =
                Loader.loadPDF(file.getBytes())) {

            PDFTextStripper stripper =
                    new PDFTextStripper();

            String extractedText =
                    stripper.getText(document).trim();

            if (extractedText.isBlank()) {
                throw new IllegalArgumentException(
                        "The uploaded PDF contains no extractable text");
            }

            return extractedText;

        } catch (IOException ex) {
            throw new IllegalArgumentException(
                    "Invalid or unreadable PDF file", ex);
        }
    }
    
    public String extractText(byte[] pdfBytes) {

        if (pdfBytes == null || pdfBytes.length == 0) {
            throw new IllegalArgumentException(
                    "Resume PDF is empty");
        }

        try (PDDocument document = Loader.loadPDF(pdfBytes)) {

            PDFTextStripper stripper = new PDFTextStripper();

            String extractedText = stripper.getText(document).trim();

            if (extractedText.isBlank()) {
                throw new IllegalArgumentException(
                        "PDF contains no extractable text");
            }

            return extractedText;

        } catch (IOException ex) {
            throw new IllegalArgumentException(
                    "Invalid or unreadable PDF file", ex);
        }
    }
}
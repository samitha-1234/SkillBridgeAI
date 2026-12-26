package com.skillbridgeai.service;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;

@Service
public class PDFResumeService {

    public String extractText(String filePath) {

        try {

            File file = new File(filePath);

            if (!file.exists()) {
                return "";
            }

            PDDocument document = Loader.loadPDF(file);

            PDFTextStripper stripper = new PDFTextStripper();

            String text = stripper.getText(document);

            document.close();

            return text.toLowerCase();

        } catch (IOException e) {

            e.printStackTrace();

            return "";

        }

    }

}
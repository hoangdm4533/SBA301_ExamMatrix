package com.agai.examgen.service;

import org.springframework.stereotype.Service;

@Service
public class ExportService {

    // Service for exporting exams to different formats (PDF, Word, etc.)

    public byte[] exportToPdf(Long examId) {
        // TODO: Implement PDF export
        return new byte[0];
    }

    public byte[] exportToWord(Long examId) {
        // TODO: Implement Word export
        return new byte[0];
    }
}


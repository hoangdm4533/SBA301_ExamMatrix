package com.agai.examgen.dto;

/**
 * Documentation class for enum values used in API testing
 * This helps with Swagger UI testing by providing valid enum values
 */
public class EnumValues {

    /**
     * Question Types for testing
     */
    public enum QuestionTypeValues {
        MULTIPLE_CHOICE,
        SHORT_ANSWER,
        ESSAY,
        TRUE_FALSE,
        FILL_IN_BLANK
    }

    /**
     * Difficulty Levels for testing
     */
    public enum LevelValues {
        NHAN_BIET,      // Recognition
        THONG_HIEU,     // Understanding
        VAN_DUNG        // Application
    }

    /**
     * Exam Formats for testing
     */
    public enum ExamFormatValues {
        NORMAL,
        MATHTYPE,
        LATEX
    }

    /**
     * Knowledge Source Types for testing
     */
    public enum SourceTypeValues {
        FILE,
        URL,
        TEXT
    }
}
package com.agai.examgen.dto.response;

public class QuestionDto {
    private Long id;
    private String questionText;
    private String questionType;
    private String level;
    private String lessonTitle;
    private String subjectName;
    private String gradeName;

    public QuestionDto() {}

    public QuestionDto(Long id, String questionText, String questionType, String level,
                      String lessonTitle, String subjectName, String gradeName) {
        this.id = id;
        this.questionText = questionText;
        this.questionType = questionType;
        this.level = level;
        this.lessonTitle = lessonTitle;
        this.subjectName = subjectName;
        this.gradeName = gradeName;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getQuestionText() { return questionText; }
    public void setQuestionText(String questionText) { this.questionText = questionText; }

    public String getQuestionType() { return questionType; }
    public void setQuestionType(String questionType) { this.questionType = questionType; }

    public String getLevel() { return level; }
    public void setLevel(String level) { this.level = level; }

    public String getLessonTitle() { return lessonTitle; }
    public void setLessonTitle(String lessonTitle) { this.lessonTitle = lessonTitle; }

    public String getSubjectName() { return subjectName; }
    public void setSubjectName(String subjectName) { this.subjectName = subjectName; }

    public String getGradeName() { return gradeName; }
    public void setGradeName(String gradeName) { this.gradeName = gradeName; }
}

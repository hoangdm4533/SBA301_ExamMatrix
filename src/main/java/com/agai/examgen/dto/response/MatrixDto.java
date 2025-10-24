package com.agai.examgen.dto.response;

public class MatrixDto {
    private Long id;
    private String subjectName;
    private String gradeName;
    private String level;
    private Integer questionCount;

    public MatrixDto() {}

    public MatrixDto(Long id, String subjectName, String gradeName, String level, Integer questionCount) {
        this.id = id;
        this.subjectName = subjectName;
        this.gradeName = gradeName;
        this.level = level;
        this.questionCount = questionCount;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getSubjectName() { return subjectName; }
    public void setSubjectName(String subjectName) { this.subjectName = subjectName; }

    public String getGradeName() { return gradeName; }
    public void setGradeName(String gradeName) { this.gradeName = gradeName; }

    public String getLevel() { return level; }
    public void setLevel(String level) { this.level = level; }

    public Integer getQuestionCount() { return questionCount; }
    public void setQuestionCount(Integer questionCount) { this.questionCount = questionCount; }
}

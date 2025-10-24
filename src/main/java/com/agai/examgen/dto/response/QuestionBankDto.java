package com.agai.examgen.dto.response;

public class QuestionBankDto {
    private Long id;
    private String name;
    private String description;
    private String subjectName;
    private String gradeName;
    private String createdByName;

    public QuestionBankDto() {}

    public QuestionBankDto(Long id, String name, String description, String subjectName, String gradeName, String createdByName) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.subjectName = subjectName;
        this.gradeName = gradeName;
        this.createdByName = createdByName;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getSubjectName() { return subjectName; }
    public void setSubjectName(String subjectName) { this.subjectName = subjectName; }

    public String getGradeName() { return gradeName; }
    public void setGradeName(String gradeName) { this.gradeName = gradeName; }

    public String getCreatedByName() { return createdByName; }
    public void setCreatedByName(String createdByName) { this.createdByName = createdByName; }
}

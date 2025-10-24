package com.agai.examgen.dto.response;

public class LessonDto {
    private Long id;
    private String title;
    private String description;
    private Integer lessonOrder;
    private String subjectName;
    private String gradeName;

    public LessonDto() {}

    public LessonDto(Long id, String title, String description, Integer lessonOrder, String subjectName, String gradeName) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.lessonOrder = lessonOrder;
        this.subjectName = subjectName;
        this.gradeName = gradeName;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Integer getLessonOrder() { return lessonOrder; }
    public void setLessonOrder(Integer lessonOrder) { this.lessonOrder = lessonOrder; }

    public String getSubjectName() { return subjectName; }
    public void setSubjectName(String subjectName) { this.subjectName = subjectName; }

    public String getGradeName() { return gradeName; }
    public void setGradeName(String gradeName) { this.gradeName = gradeName; }
}

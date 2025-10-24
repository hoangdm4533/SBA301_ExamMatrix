package com.agai.examgen.dto.request;

import com.agai.examgen.entity.KnowledgeSource;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FileUploadRequest {

    @NotNull(message = "Lesson ID is required")
    private Long lessonId;

    private String description;

    private KnowledgeSource.SourceType sourceType = KnowledgeSource.SourceType.FILE;

    private String url; // For URL type sources
}
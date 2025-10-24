package com.agai.examgen.service;

import com.agai.examgen.dto.request.FileUploadRequest;
import com.agai.examgen.entity.KnowledgeSource;
import com.agai.examgen.entity.Lesson;
import com.agai.examgen.entity.Teacher;
import com.agai.examgen.repository.KnowledgeSourceRepository;
import com.agai.examgen.repository.LessonRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class FileUploadService {

    private final KnowledgeSourceRepository knowledgeSourceRepository;
    private final LessonRepository lessonRepository;

    @Value("${app.upload.dir:uploads}")
    private String uploadDir;

    public KnowledgeSource uploadFile(MultipartFile file, FileUploadRequest request, Teacher teacher) {
        try {
            // Create upload directory if it doesn't exist
            Path uploadPath = Paths.get(uploadDir);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            // Generate unique filename
            String originalFilename = file.getOriginalFilename();
            String fileExtension = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                fileExtension = originalFilename.substring(originalFilename.lastIndexOf("."));
            }
            String uniqueFilename = UUID.randomUUID().toString() + fileExtension;

            // Save file
            Path filePath = uploadPath.resolve(uniqueFilename);
            Files.copy(file.getInputStream(), filePath);

            // Get lesson
            Lesson lesson = lessonRepository.findById(request.getLessonId())
                    .orElseThrow(() -> new RuntimeException("Lesson not found"));

            // Create knowledge source entity
            KnowledgeSource knowledgeSource = new KnowledgeSource();
            knowledgeSource.setFileName(uniqueFilename);
            knowledgeSource.setOriginalFileName(originalFilename);
            knowledgeSource.setFilePath(filePath.toString());
            knowledgeSource.setContentType(file.getContentType());
            knowledgeSource.setFileSize(file.getSize());
            knowledgeSource.setSourceType(KnowledgeSource.SourceType.FILE);
            knowledgeSource.setDescription(request.getDescription());
            knowledgeSource.setLesson(lesson);
            knowledgeSource.setUploadedBy(teacher);

            return knowledgeSourceRepository.save(knowledgeSource);

        } catch (IOException e) {
            throw new RuntimeException("Failed to upload file: " + e.getMessage());
        }
    }

    public KnowledgeSource saveUrlSource(String url, FileUploadRequest request, Teacher teacher) {
        Lesson lesson = lessonRepository.findById(request.getLessonId())
                .orElseThrow(() -> new RuntimeException("Lesson not found"));

        KnowledgeSource knowledgeSource = new KnowledgeSource();
        knowledgeSource.setFileName(url);
        knowledgeSource.setOriginalFileName(url);
        knowledgeSource.setFilePath(url);
        knowledgeSource.setContentType("text/url");
        knowledgeSource.setSourceType(KnowledgeSource.SourceType.URL);
        knowledgeSource.setDescription(request.getDescription());
        knowledgeSource.setLesson(lesson);
        knowledgeSource.setUploadedBy(teacher);

        return knowledgeSourceRepository.save(knowledgeSource);
    }

    @Transactional(readOnly = true)
    public List<KnowledgeSource> getKnowledgeSourcesByLesson(Long lessonId) {
        return knowledgeSourceRepository.findByLessonId(lessonId);
    }

    @Transactional(readOnly = true)
    public List<KnowledgeSource> getKnowledgeSourcesByTeacher(Teacher teacher) {
        return knowledgeSourceRepository.findByUploadedBy(teacher);
    }

    public void deleteKnowledgeSource(Long id) {
        KnowledgeSource source = knowledgeSourceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Knowledge source not found"));

        // Delete file if it's a file type and exists
        if (source.getSourceType() == KnowledgeSource.SourceType.FILE) {
            try {
                Path filePath = Paths.get(source.getFilePath());
                if (Files.exists(filePath)) {
                    Files.delete(filePath);
                }
            } catch (IOException e) {
                // Log error but continue with deletion from database
                System.err.println("Failed to delete file: " + e.getMessage());
            }
        }

        knowledgeSourceRepository.delete(source);
    }

    public byte[] downloadFile(Long knowledgeSourceId) {
        KnowledgeSource source = knowledgeSourceRepository.findById(knowledgeSourceId)
                .orElseThrow(() -> new RuntimeException("Knowledge source not found"));

        if (source.getSourceType() != KnowledgeSource.SourceType.FILE) {
            throw new RuntimeException("Cannot download non-file source");
        }

        try {
            Path filePath = Paths.get(source.getFilePath());
            return Files.readAllBytes(filePath);
        } catch (IOException e) {
            throw new RuntimeException("Failed to read file: " + e.getMessage());
        }
    }
}
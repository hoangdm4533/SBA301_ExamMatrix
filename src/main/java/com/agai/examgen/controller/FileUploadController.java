package com.agai.examgen.controller;

import com.agai.examgen.dto.request.FileUploadRequest;
import com.agai.examgen.dto.response.ApiResponse;
import com.agai.examgen.entity.KnowledgeSource;
import com.agai.examgen.entity.Teacher;
import com.agai.examgen.service.FileUploadService;
import com.agai.examgen.security.UserDetailsServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/files")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class FileUploadController {

    private final FileUploadService fileUploadService;
    private final UserDetailsServiceImpl userDetailsService;

    @PostMapping("/upload")
    public ResponseEntity<ApiResponse<KnowledgeSource>> uploadFile(
            @RequestParam("file") MultipartFile file,
            @RequestParam("lessonId") Long lessonId,
            @RequestParam(value = "description", required = false) String description,
            Authentication authentication) {

        Teacher teacher = userDetailsService.getCurrentTeacher(authentication);

        FileUploadRequest request = new FileUploadRequest();
        request.setLessonId(lessonId);
        request.setDescription(description);
        request.setSourceType(KnowledgeSource.SourceType.FILE);

        KnowledgeSource knowledgeSource = fileUploadService.uploadFile(file, request, teacher);
        return ResponseEntity.ok(new ApiResponse<>("success", "File uploaded successfully", knowledgeSource));
    }

    @PostMapping("/url")
    public ResponseEntity<ApiResponse<KnowledgeSource>> saveUrlSource(
            @RequestParam("url") String url,
            @RequestParam("lessonId") Long lessonId,
            @RequestParam(value = "description", required = false) String description,
            Authentication authentication) {

        Teacher teacher = userDetailsService.getCurrentTeacher(authentication);

        FileUploadRequest request = new FileUploadRequest();
        request.setLessonId(lessonId);
        request.setDescription(description);
        request.setUrl(url);
        request.setSourceType(KnowledgeSource.SourceType.URL);

        KnowledgeSource knowledgeSource = fileUploadService.saveUrlSource(url, request, teacher);
        return ResponseEntity.ok(new ApiResponse<>("success", "URL source saved successfully", knowledgeSource));
    }

    @GetMapping("/lesson/{lessonId}")
    public ResponseEntity<ApiResponse<List<KnowledgeSource>>> getKnowledgeSourcesByLesson(@PathVariable Long lessonId) {
        List<KnowledgeSource> sources = fileUploadService.getKnowledgeSourcesByLesson(lessonId);
        return ResponseEntity.ok(new ApiResponse<>("success", "Knowledge sources retrieved successfully", sources));
    }

    @GetMapping("/my-uploads")
    public ResponseEntity<ApiResponse<List<KnowledgeSource>>> getMyUploads(Authentication authentication) {
        Teacher teacher = userDetailsService.getCurrentTeacher(authentication);
        List<KnowledgeSource> sources = fileUploadService.getKnowledgeSourcesByTeacher(teacher);
        return ResponseEntity.ok(new ApiResponse<>("success", "Your uploads retrieved successfully", sources));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteKnowledgeSource(@PathVariable Long id) {
        fileUploadService.deleteKnowledgeSource(id);
        return ResponseEntity.ok(new ApiResponse<>("success", "Knowledge source deleted successfully", null));
    }

    @GetMapping("/download/{id}")
    public ResponseEntity<byte[]> downloadFile(@PathVariable Long id) {
        byte[] fileData = fileUploadService.downloadFile(id);

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"downloaded_file\"")
                .body(fileData);
    }
}
package com.agai.examgen.controller;

import com.agai.examgen.dto.response.QuestionBankDto;
import com.agai.examgen.dto.response.PagedResponse;
import com.agai.examgen.entity.QuestionBank;
import com.agai.examgen.repository.QuestionBankRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/question-banks")
@Tag(name = "Question Banks", description = "Question Bank management - Easy to use!")
public class SimpleQuestionBankController {

    @Autowired
    private QuestionBankRepository questionBankRepository;

    @GetMapping
    @Operation(summary = "Get all question banks", description = "Get paginated list of question banks with clean data")
    public ResponseEntity<PagedResponse<QuestionBankDto>> getAllQuestionBanks(
            @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size);
        Page<QuestionBank> bankPage = questionBankRepository.findAll(pageable);

        List<QuestionBankDto> bankDtos = bankPage.getContent().stream()
                .map(bank -> new QuestionBankDto(
                    bank.getId(),
                    bank.getName(),
                    bank.getDescription(),
                    bank.getSubject() != null ? bank.getSubject().getName() : null,
                    bank.getGrade() != null ? bank.getGrade().getName() : null,
                    bank.getCreatedBy() != null ? bank.getCreatedBy().getFullName() : null
                ))
                .collect(Collectors.toList());

        PagedResponse<QuestionBankDto> response = new PagedResponse<>(
            bankDtos, page, size, bankPage.getTotalElements()
        );

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get question bank by ID", description = "Get specific question bank details")
    public ResponseEntity<QuestionBankDto> getQuestionBankById(@PathVariable Long id) {
        return questionBankRepository.findById(id)
                .map(bank -> ResponseEntity.ok(new QuestionBankDto(
                    bank.getId(),
                    bank.getName(),
                    bank.getDescription(),
                    bank.getSubject() != null ? bank.getSubject().getName() : null,
                    bank.getGrade() != null ? bank.getGrade().getName() : null,
                    bank.getCreatedBy() != null ? bank.getCreatedBy().getFullName() : null
                )))
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/subject/{subjectId}")
    @Operation(summary = "Get question banks by subject", description = "Get all question banks for a specific subject")
    public ResponseEntity<List<QuestionBankDto>> getQuestionBanksBySubject(@PathVariable Long subjectId) {
        List<QuestionBank> banks = questionBankRepository.findBySubjectId(subjectId);

        List<QuestionBankDto> bankDtos = banks.stream()
                .map(bank -> new QuestionBankDto(
                    bank.getId(),
                    bank.getName(),
                    bank.getDescription(),
                    bank.getSubject() != null ? bank.getSubject().getName() : null,
                    bank.getGrade() != null ? bank.getGrade().getName() : null,
                    bank.getCreatedBy() != null ? bank.getCreatedBy().getFullName() : null
                ))
                .collect(Collectors.toList());

        return ResponseEntity.ok(bankDtos);
    }
}

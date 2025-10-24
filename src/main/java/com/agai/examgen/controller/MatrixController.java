package com.agai.examgen.controller;

import com.agai.examgen.dto.response.MatrixDto;
import com.agai.examgen.dto.response.PagedResponse;
import com.agai.examgen.entity.Matrix;
import com.agai.examgen.repository.MatrixRepository;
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
@RequestMapping("/api/matrix")
@Tag(name = "Matrix", description = "Matrix management endpoints")
public class MatrixController {

    @Autowired
    private MatrixRepository matrixRepository;

    @GetMapping
    @Operation(summary = "Get matrices with pagination", description = "Returns paginated lightweight matrix data")
    public ResponseEntity<PagedResponse<MatrixDto>> getAllMatrices(
            @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "20") int size) {

        Pageable pageable = PageRequest.of(page, size);
        Page<Matrix> matrixPage = matrixRepository.findAll(pageable);

        List<MatrixDto> matrixDtos = matrixPage.getContent().stream()
                .map(matrix -> new MatrixDto(
                    matrix.getId(),
                    matrix.getSubject() != null ? matrix.getSubject().getName() : null,
                    matrix.getGrade() != null ? matrix.getGrade().getName() : null,
                    matrix.getLevel() != null ? matrix.getLevel().toString() : null,
                    matrix.getQuestionCount()
                ))
                .collect(Collectors.toList());

        PagedResponse<MatrixDto> response = new PagedResponse<>(
            matrixDtos, page, size, matrixPage.getTotalElements()
        );

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get matrix by ID", description = "Get a specific matrix by ID")
    public ResponseEntity<MatrixDto> getMatrixById(@PathVariable Long id) {
        return matrixRepository.findById(id)
                .map(matrix -> ResponseEntity.ok(new MatrixDto(
                    matrix.getId(),
                    matrix.getSubject() != null ? matrix.getSubject().getName() : null,
                    matrix.getGrade() != null ? matrix.getGrade().getName() : null,
                    matrix.getLevel() != null ? matrix.getLevel().toString() : null,
                    matrix.getQuestionCount()
                )))
                .orElse(ResponseEntity.notFound().build());
    }
}

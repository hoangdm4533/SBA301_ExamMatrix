package com.agai.examgen.controller;

import com.agai.examgen.dto.response.ApiResponse;
import com.agai.examgen.entity.*;
import com.agai.examgen.repository.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@Tag(name = "Admin - Database Management", description = "Database reset and management")
public class DatabaseResetController {

    private final QuestionRepository questionRepository;
    private final ExamRepository examRepository;
    private final QuestionBankRepository questionBankRepository;
    private final MatrixRepository matrixRepository;
    private final SubjectRepository subjectRepository;
    private final GradeRepository gradeRepository;
    private final LessonRepository lessonRepository;
    private final TeacherRepository teacherRepository;

    @Operation(
        summary = "Update Questions with Options",
        description = "Update all existing questions to have proper options"
    )
    @PostMapping("/update-question-options")
    public ResponseEntity<ApiResponse<String>> updateQuestionOptions() {
        try {
            System.out.println("=== UPDATING QUESTIONS WITH OPTIONS ===");

            var questions = questionRepository.findAll();
            int updatedCount = 0;

            for (Question question : questions) {
                // Only update MULTIPLE_CHOICE questions that don't have options
                if (question.getQuestionType() == QuestionType.MULTIPLE_CHOICE && question.getOptions() == null) {
                    Options options = new Options();
                    options.setOptionA("Đáp án A cho: " + question.getQuestionText().substring(0, Math.min(30, question.getQuestionText().length())));
                    options.setOptionB("Đáp án B cho: " + question.getQuestionText().substring(0, Math.min(30, question.getQuestionText().length())));
                    options.setOptionC("Đáp án C cho: " + question.getQuestionText().substring(0, Math.min(30, question.getQuestionText().length())));
                    options.setOptionD("Đáp án D cho: " + question.getQuestionText().substring(0, Math.min(30, question.getQuestionText().length())));
                    options.setQuestion(question);
                    question.setOptions(options);

                    questionRepository.save(question);
                    updatedCount++;
                }
            }

            System.out.println("✓ Updated " + updatedCount + " questions with options");

            return ResponseEntity.ok(new ApiResponse<>(
                "success",
                "Updated " + updatedCount + " questions with options",
                "Total questions: " + questions.size() + ", Updated: " + updatedCount
            ));
        } catch (Exception e) {
            System.err.println("ERROR updating questions: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.ok(new ApiResponse<>("error", "Failed to update questions: " + e.getMessage(), null));
        }
    }

    @Operation(
        summary = "Clear All Data",
        description = "Clear all exams, questions, and related data (WARNING: This cannot be undone!)"
    )
    @DeleteMapping("/clear-all-data")
    public ResponseEntity<ApiResponse<String>> clearAllData() {
        try {
            System.out.println("=== CLEARING ALL DATA ===");

            // Delete in correct order to avoid foreign key constraints
            examRepository.deleteAll();
            System.out.println("✓ Cleared exams");

            questionRepository.deleteAll();
            System.out.println("✓ Cleared questions");

            questionBankRepository.deleteAll();
            System.out.println("✓ Cleared question banks");

            matrixRepository.deleteAll();
            System.out.println("✓ Cleared matrices");

            return ResponseEntity.ok(new ApiResponse<>(
                "success",
                "All data cleared successfully. Restart the application to reinitialize data.",
                null
            ));
        } catch (Exception e) {
            System.err.println("ERROR clearing data: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.ok(new ApiResponse<>("error", "Failed to clear data: " + e.getMessage(), null));
        }
    }

    @Operation(
        summary = "Get Database Stats",
        description = "Get statistics about current database state"
    )
    @GetMapping("/database-stats")
    public ResponseEntity<ApiResponse<DatabaseStats>> getDatabaseStats() {
        DatabaseStats stats = new DatabaseStats();
        stats.setTotalQuestions(questionRepository.count());
        stats.setTotalExams(examRepository.count());
        stats.setTotalQuestionBanks(questionBankRepository.count());
        stats.setTotalMatrices(matrixRepository.count());

        // Count questions without options
        long questionsWithoutOptions = questionRepository.findAll().stream()
            .filter(q -> q.getQuestionType() == QuestionType.MULTIPLE_CHOICE && q.getOptions() == null)
            .count();
        stats.setQuestionsWithoutOptions(questionsWithoutOptions);

        return ResponseEntity.ok(new ApiResponse<>("success", "Database statistics", stats));
    }

    @Operation(
        summary = "Force Reinitialize Data",
        description = "Force reinitialize all sample data (subjects, grades, lessons, questions with options)"
    )
    @PostMapping("/force-reinitialize")
    public ResponseEntity<ApiResponse<String>> forceReinitialize() {
        try {
            System.out.println("=== FORCE REINITIALIZING DATA ===");

            // Clear existing data first (except teachers)
            examRepository.deleteAll();
            questionRepository.deleteAll();
            questionBankRepository.deleteAll();
            matrixRepository.deleteAll();

            // Now reinitialize everything
            initializeSampleData();

            return ResponseEntity.ok(new ApiResponse<>(
                "success",
                "Data reinitialized successfully with full sample questions and options",
                "Check database-stats to see the new data"
            ));
        } catch (Exception e) {
            System.err.println("ERROR reinitializing data: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.ok(new ApiResponse<>("error", "Failed to reinitialize: " + e.getMessage(), null));
        }
    }

    private void initializeSampleData() {
        // Get existing subjects, grades, lessons (or create if not exists)
        Subject math = subjectRepository.findByName("Toán học").orElseGet(() -> {
            Subject s = new Subject();
            s.setName("Toán học");
            s.setDescription("Môn Toán học");
            return subjectRepository.save(s);
        });

        Subject physics = subjectRepository.findByName("Vật lí").orElseGet(() -> {
            Subject s = new Subject();
            s.setName("Vật lí");
            s.setDescription("Môn Vật lí");
            return subjectRepository.save(s);
        });

        Grade grade10 = gradeRepository.findByName("Lớp 10").orElseGet(() -> {
            Grade g = new Grade();
            g.setName("Lớp 10");
            g.setDescription("Lớp 10");
            return gradeRepository.save(g);
        });

        Grade grade11 = gradeRepository.findByName("Lớp 11").orElseGet(() -> {
            Grade g = new Grade();
            g.setName("Lớp 11");
            g.setDescription("Lớp 11");
            return gradeRepository.save(g);
        });

        // Get or create teacher
        Teacher admin = teacherRepository.findByUsername("admin").orElseThrow(() ->
            new RuntimeException("Admin teacher not found. Please create admin user first."));

        // Create lessons if not exist
        Lesson mathLesson1 = createOrGetLesson("Mệnh đề và tập hợp", math, grade10, 1);
        Lesson mathLesson2 = createOrGetLesson("Hàm số bậc nhất", math, grade10, 2);
        Lesson mathLesson3 = createOrGetLesson("Phương trình bậc hai", math, grade10, 3);

        // Create detailed questions with full options
        createDetailedQuestions(mathLesson1, admin);
        createDetailedQuestions(mathLesson2, admin);
        createDetailedQuestions(mathLesson3, admin);

        // Create question banks
        createQuestionBankWithQuestions(math, grade10, admin);

        // Create matrices
        createMatrices(math, grade10);

        System.out.println("✅ Sample data initialized successfully!");
    }

    private Lesson createOrGetLesson(String title, Subject subject, Grade grade, int order) {
        return lessonRepository.findByTitleAndSubjectAndGrade(title, subject, grade).orElseGet(() -> {
            Lesson lesson = new Lesson();
            lesson.setTitle(title);
            lesson.setSubject(subject);
            lesson.setGrade(grade);
            lesson.setLessonOrder(order);
            return lessonRepository.save(lesson);
        });
    }

    private void createDetailedQuestions(Lesson lesson, Teacher teacher) {
        // Create 10 detailed questions for each lesson
        String[][] questionsData = {
            {"Mệnh đề nào sau đây là mệnh đề đúng?", "2 + 2 = 4", "2 + 2 = 5", "3 > 5", "1 = 0", "A"},
            {"Cho tập hợp A = {1, 2, 3}. Số phần tử của A là?", "2", "3", "4", "5", "B"},
            {"Phép hợp của hai tập hợp A và B ký hiệu là?", "A ∩ B", "A ∪ B", "A \\ B", "A × B", "B"},
            {"Tập hợp rỗng được ký hiệu là?", "∅", "0", "{}", "NULL", "A"},
            {"Cho A = {x ∈ ℕ | x < 5}. Tập A có bao nhiêu phần tử?", "4", "5", "6", "Vô số", "B"},
            {"Mệnh đề phủ định của 'Mọi số tự nhiên đều lớn hơn 0' là?", "Mọi số tự nhiên đều nhỏ hơn 0", "Tồn tại số tự nhiên không lớn hơn 0", "Không có số tự nhiên nào lớn hơn 0", "Một số tự nhiên lớn hơn 0", "B"},
            {"Cho hai tập hợp A = {1, 2} và B = {2, 3}. A ∩ B = ?", "{1}", "{2}", "{3}", "{1, 2, 3}", "B"},
            {"Tập hợp các số tự nhiên được ký hiệu là?", "ℤ", "ℕ", "ℚ", "ℝ", "B"},
            {"Cho A ⊂ B. Khẳng định nào sau đây đúng?", "Mọi phần tử của A đều thuộc B", "Mọi phần tử của B đều thuộc A", "A = B", "A và B không có phần tử chung", "A"},
            {"Số phần tử của tập hợp ∅ là?", "0", "1", "∅", "Không xác định", "A"}
        };

        for (int i = 0; i < questionsData.length; i++) {
            String[] data = questionsData[i];
            Question question = new Question();
            question.setQuestionText(data[0]);
            question.setQuestionType(QuestionType.MULTIPLE_CHOICE);
            question.setLevel(i < 3 ? Level.NHAN_BIET : (i < 7 ? Level.THONG_HIEU : Level.VAN_DUNG));
            question.setLesson(lesson);
            question.setCreatedBy(teacher);
            question.setCorrectAnswer(data[5]);
            question.setExplanation("Giải thích: Đáp án " + data[5] + " là đúng vì " + data[Integer.parseInt(data[5], 36) - 9]);

            // Create options
            Options options = new Options();
            options.setOptionA("A. " + data[1]);
            options.setOptionB("B. " + data[2]);
            options.setOptionC("C. " + data[3]);
            options.setOptionD("D. " + data[4]);
            options.setQuestion(question);
            question.setOptions(options);

            questionRepository.save(question);
        }

        System.out.println("✓ Created " + questionsData.length + " questions for lesson: " + lesson.getTitle());
    }

    private void createQuestionBankWithQuestions(Subject subject, Grade grade, Teacher teacher) {
        QuestionBank bank = new QuestionBank();
        bank.setName("Ngân hàng câu hỏi " + subject.getName() + " - " + grade.getName());
        bank.setDescription("Tổng hợp các câu hỏi môn " + subject.getName() + " lớp " + grade.getName());
        bank.setSubject(subject);
        bank.setGrade(grade);
        bank.setCreatedBy(teacher);
        questionBankRepository.save(bank);

        System.out.println("✓ Created question bank: " + bank.getName());
    }

    private void createMatrices(Subject subject, Grade grade) {
        Matrix matrix1 = new Matrix();
        matrix1.setSubject(subject);
        matrix1.setGrade(grade);
        matrix1.setLevel(Level.NHAN_BIET);
        matrix1.setQuestionCount(5);
        matrixRepository.save(matrix1);

        Matrix matrix2 = new Matrix();
        matrix2.setSubject(subject);
        matrix2.setGrade(grade);
        matrix2.setLevel(Level.THONG_HIEU);
        matrix2.setQuestionCount(3);
        matrixRepository.save(matrix2);

        Matrix matrix3 = new Matrix();
        matrix3.setSubject(subject);
        matrix3.setGrade(grade);
        matrix3.setLevel(Level.VAN_DUNG);
        matrix3.setQuestionCount(2);
        matrixRepository.save(matrix3);

        System.out.println("✓ Created matrices for " + subject.getName());
    }

    // Inner class for stats
    public static class DatabaseStats {
        private long totalQuestions;
        private long totalExams;
        private long totalQuestionBanks;
        private long totalMatrices;
        private long questionsWithoutOptions;

        public long getTotalQuestions() {
            return totalQuestions;
        }

        public void setTotalQuestions(long totalQuestions) {
            this.totalQuestions = totalQuestions;
        }

        public long getTotalExams() {
            return totalExams;
        }

        public void setTotalExams(long totalExams) {
            this.totalExams = totalExams;
        }

        public long getTotalQuestionBanks() {
            return totalQuestionBanks;
        }

        public void setTotalQuestionBanks(long totalQuestionBanks) {
            this.totalQuestionBanks = totalQuestionBanks;
        }

        public long getTotalMatrices() {
            return totalMatrices;
        }

        public void setTotalMatrices(long totalMatrices) {
            this.totalMatrices = totalMatrices;
        }

        public long getQuestionsWithoutOptions() {
            return questionsWithoutOptions;
        }

        public void setQuestionsWithoutOptions(long questionsWithoutOptions) {
            this.questionsWithoutOptions = questionsWithoutOptions;
        }
    }
}


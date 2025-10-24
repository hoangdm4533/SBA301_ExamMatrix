package com.agai.examgen.config;

import com.agai.examgen.entity.*;
import com.agai.examgen.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final SubjectRepository subjectRepository;
    private final GradeRepository gradeRepository;
    private final LessonRepository lessonRepository;
    private final TeacherRepository teacherRepository;
    private final QuestionBankRepository questionBankRepository;
    private final MatrixRepository matrixRepository;
    private final ExamRepository examRepository;
    private final QuestionRepository questionRepository;
    private final LearningObjectiveRepository learningObjectiveRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        // Run if subjects table is empty
        if (subjectRepository.count() == 0) {
            initializeData();
        }
    }

    private void initializeData() {
        System.out.println("🚀 Starting comprehensive data initialization...");

        // Create subjects
        Subject math = createSubject("Toán học", "Môn Toán học");
        Subject physics = createSubject("Vật lí", "Môn Vật lí");
        Subject chemistry = createSubject("Hóa học", "Môn Hóa học");
        Subject biology = createSubject("Sinh học", "Môn Sinh học");
        Subject literature = createSubject("Ngữ văn", "Môn Ngữ văn");

        // Create grades
        Grade grade10 = createGrade("Lớp 10", "Lớp 10");
        Grade grade11 = createGrade("Lớp 11", "Lớp 11");
        Grade grade12 = createGrade("Lớp 12", "Lớp 12");

        // Create basic teachers if they don't exist
        Teacher admin = createTeacherIfNotExists("admin", "admin123", "Administrator", "admin@exam.com");
        Teacher teacher1 = createTeacherIfNotExists("teacher1", "teacher123", "Nguyễn Văn An", "teacher1@exam.com");

        // Create lessons
        Lesson mathLesson1 = createLesson("Mệnh đề và tập hợp", math, grade10, 1);
        Lesson mathLesson2 = createLesson("Hàm số bậc nhất", math, grade10, 2);
        Lesson physicsLesson1 = createLesson("Động học chất điểm", physics, grade10, 1);
        Lesson chemistryLesson1 = createLesson("Cấu tạo nguyên tử", chemistry, grade10, 1);

        // Create learning objectives
        LearningObjective obj1 = createLearningObjective("Hiểu được khái niệm mệnh đề", mathLesson1);
        LearningObjective obj2 = createLearningObjective("Vận dụng được tập hợp", mathLesson1);
        LearningObjective obj3 = createLearningObjective("Hiểu được hàm số", mathLesson2);

        // Create sample questions
        createSampleQuestions(mathLesson1, obj1, admin);
        createSampleQuestions(mathLesson2, obj3, admin);
        createSampleQuestions(physicsLesson1, obj1, teacher1);

        // Create question banks
        createSampleQuestionBanks(math, physics, chemistry, grade10, grade11, admin, teacher1);

        // Create matrices
        createSampleMatrices(math, physics, chemistry, grade10, grade11);

        // Create sample exams
        createSampleExams(math, physics, grade10, grade11, admin, teacher1);

        System.out.println("✅ Comprehensive data initialization completed!");
        System.out.println("📊 Database now contains:");
        System.out.println("   - " + subjectRepository.count() + " Subjects");
        System.out.println("   - " + gradeRepository.count() + " Grades");
        System.out.println("   - " + lessonRepository.count() + " Lessons");
        System.out.println("   - " + questionRepository.count() + " Questions");
        System.out.println("   - " + questionBankRepository.count() + " Question Banks");
        System.out.println("   - " + matrixRepository.count() + " Matrices");
        System.out.println("   - " + examRepository.count() + " Exams");
        System.out.println("   - " + teacherRepository.count() + " Teachers");
    }

    private void createSampleQuestionBanks(Subject math, Subject physics, Subject chemistry, Grade grade10, Grade grade11, Teacher admin, Teacher teacher1) {
        // Math question banks
        createQuestionBank("Ngân hàng câu hỏi Toán 10", "Tổng hợp câu hỏi Toán lớp 10", math, grade10, admin);
        createQuestionBank("Ngân hàng câu hỏi Toán 11", "Tổng hợp câu hỏi Toán lớp 11", math, grade11, admin);

        // Physics question banks
        createQuestionBank("Ngân hàng câu hỏi Vật lí 10", "Tổng hợp câu hỏi Vật lí lớp 10", physics, grade10, teacher1);
        createQuestionBank("Ngân hàng câu hỏi Vật lí 11", "Tổng hợp câu hỏi Vật lí lớp 11", physics, grade11, teacher1);

        // Chemistry question banks
        createQuestionBank("Ngân hàng câu hỏi Hóa 10", "Tổng hợp câu hỏi Hóa học lớp 10", chemistry, grade10, admin);
    }

    private void createQuestionBank(String name, String description, Subject subject, Grade grade, Teacher teacher) {
        QuestionBank bank = new QuestionBank();
        bank.setName(name);
        bank.setDescription(description);
        bank.setSubject(subject);
        bank.setGrade(grade);
        bank.setCreatedBy(teacher);
        questionBankRepository.save(bank);
    }

    private void createSampleMatrices(Subject math, Subject physics, Subject chemistry, Grade grade10, Grade grade11) {
        // Math matrices
        createMatrix(math, grade10, Level.NHAN_BIET, 5);
        createMatrix(math, grade10, Level.THONG_HIEU, 3);
        createMatrix(math, grade10, Level.VAN_DUNG, 2);

        // Physics matrices
        createMatrix(physics, grade10, Level.NHAN_BIET, 4);
        createMatrix(physics, grade10, Level.THONG_HIEU, 3);

        // Chemistry matrices
        createMatrix(chemistry, grade10, Level.NHAN_BIET, 3);
        createMatrix(chemistry, grade10, Level.VAN_DUNG, 2);
    }

    private void createMatrix(Subject subject, Grade grade, Level level, int questionCount) {
        Matrix matrix = new Matrix();
        matrix.setSubject(subject);
        matrix.setGrade(grade);
        matrix.setLevel(level);
        matrix.setQuestionCount(questionCount);
        matrixRepository.save(matrix);
    }

    private void createSampleExams(Subject math, Subject physics, Grade grade10, Grade grade11, Teacher admin, Teacher teacher1) {
        // Math exams
        createExam("Đề kiểm tra Toán 10 - Giữa kì 1", "Đề kiểm tra giữa học kì 1 môn Toán lớp 10",
                  math, grade10, admin, 90, 20);
        createExam("Đề kiểm tra Toán 11 - Cuối kì 1", "Đề kiểm tra cuối học kì 1 môn Toán lớp 11",
                  math, grade11, admin, 120, 25);

        // Physics exams
        createExam("Đề kiểm tra Vật lí 10 - 15 phút", "Đề kiểm tra 15 phút chương Động học",
                  physics, grade10, teacher1, 15, 5);
        createExam("Đề kiểm tra Vật lí 11 - Giữa kì", "Đề kiểm tra giữa kì môn Vật lí lớp 11",
                  physics, grade11, teacher1, 90, 18);
    }

    private void createExam(String title, String description, Subject subject, Grade grade, Teacher teacher, int duration, int totalQuestions) {
        Exam exam = new Exam();
        exam.setTitle(title);
        exam.setDescription(description);
        exam.setSubject(subject);
        exam.setGrade(grade);
        exam.setTeacher(teacher);
        exam.setDuration(duration);
        exam.setTotalQuestions(totalQuestions);
        exam.setFormat(Exam.ExamFormat.NORMAL);
        exam.setGeneratedContent("Nội dung đề thi được tạo tự động cho " + subject.getName());
        exam.setAnswerKey("Đáp án: 1A, 2B, 3C, 4D, 5A...");
        exam.setMatrixContent("Ma trận đề thi " + subject.getName());
        exam.setSpecificationContent("Bản đặc tả đề thi " + subject.getName());
        examRepository.save(exam);
    }

    private LearningObjective createLearningObjective(String description, Lesson lesson) {
        LearningObjective objective = new LearningObjective();
        objective.setDescription(description);
        objective.setLesson(lesson);
        return learningObjectiveRepository.save(objective);
    }

    private void createSampleQuestions(Lesson lesson, LearningObjective objective, Teacher teacher) {
        // Create 3 sample questions for each lesson
        for (int i = 1; i <= 3; i++) {
            Question question = new Question();
            question.setQuestionText("Câu hỏi " + i + " về " + lesson.getTitle() + "?");
            question.setQuestionType(QuestionType.MULTIPLE_CHOICE);
            question.setLevel(Level.THONG_HIEU);
            question.setLesson(lesson);
            question.setCreatedBy(teacher);
            question.setCorrectAnswer("A");
            question.setExplanation("Giải thích cho câu hỏi " + i);

            // Create options for MULTIPLE_CHOICE questions
            Options options = new Options();
            options.setOptionA("Đáp án A cho câu " + i);
            options.setOptionB("Đáp án B cho câu " + i);
            options.setOptionC("Đáp án C cho câu " + i);
            options.setOptionD("Đáp án D cho câu " + i);
            options.setQuestion(question);
            question.setOptions(options);

            questionRepository.save(question);
        }
    }

    private Subject createSubject(String name, String description) {
        Subject subject = new Subject();
        subject.setName(name);
        subject.setDescription(description);
        return subjectRepository.save(subject);
    }

    private Grade createGrade(String name, String description) {
        Grade grade = new Grade();
        grade.setName(name);
        grade.setDescription(description);
        return gradeRepository.save(grade);
    }

    private Teacher createTeacherIfNotExists(String username, String password, String fullName, String email) {
        return teacherRepository.findByUsername(username).orElseGet(() -> {
            Teacher teacher = new Teacher();
            teacher.setUsername(username);
            teacher.setPassword(passwordEncoder.encode(password));
            teacher.setFullName(fullName);
            teacher.setEmail(email);
            return teacherRepository.save(teacher);
        });
    }

    private Lesson createLesson(String title, Subject subject, Grade grade, int order) {
        Lesson lesson = new Lesson();
        lesson.setTitle(title);
        lesson.setSubject(subject);
        lesson.setGrade(grade);
        lesson.setLessonOrder(order);
        return lessonRepository.save(lesson);
    }
}

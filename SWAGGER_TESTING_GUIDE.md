# 🧪 Swagger API Testing Guide

This guide will help you test all the APIs using Swagger UI interface.

## 📋 Quick Start

### Prerequisites
1. **MySQL Server** running with:
   - Username: `root`
   - Password: `12345`
   - Port: `3306`

   📖 **Need help?** See `MYSQL_SETUP_GUIDE.md` for detailed setup instructions.

2. **Start the Application**
   ```bash
   mvn spring-boot:run
   ```

   **First run will:**
   - ✅ Create database `exam_sba` automatically
   - ✅ Create all tables using code-first approach
   - ✅ Populate with comprehensive sample data

3. **Access Swagger UI**
   Open your browser and go to: **http://localhost:8080/swagger-ui.html**

4. **Access MySQL Database** (Optional)
   ```bash
   mysql -u root -p12345
   USE exam_sba;
   SHOW TABLES;
   ```

## 🔐 Authentication Flow

### Step 1: Login to Get JWT Token

1. **Expand "Authentication" section**
2. **Click on "POST /api/auth/login"**
3. **Click "Try it out"**
4. **Use these default credentials:**
   ```json
   {
     "username": "admin",
     "password": "admin123"
   }
   ```
5. **Click "Execute"**
6. **Copy the JWT token** from the response (the `token` field)

### Step 2: Configure Authorization

1. **Click the "Authorize" button** at the top of the page
2. **Enter:** `Bearer YOUR_JWT_TOKEN` (replace YOUR_JWT_TOKEN with the token from step 1)
3. **Click "Authorize"**
4. **Click "Close"**

✅ **You're now authenticated and can test all protected endpoints!**

## 🧪 Testing Scenarios

### 1. 📚 Get Subject Data (No Auth Required)

Test the data hierarchy first:

**GET /api/subject-data/subjects**
- Click "Try it out" → "Execute"
- This will show you all subjects, grades, and lessons with their IDs

### 2. 📝 Learning Objectives Management

**GET /api/learning-objectives/lesson/{lessonId}**
- Use `lessonId: 1` (from subject data response)
- This shows learning objectives for the lesson

**POST /api/learning-objectives** (Create new objective)
```json
{
  "description": "Test learning objective",
  "lessonId": 1,
  "isCustom": true
}
```

### 3. 📊 Question Bank Operations

**POST /api/question-bank/filter** (Advanced filtering)
```json
{
  "subjectId": 1,
  "gradeId": 1,
  "lessonId": 1,
  "questionType": "MULTIPLE_CHOICE",
  "level": "THONG_HIEU",
  "page": 0,
  "size": 20
}
```

**GET /api/question-bank/lesson/{lessonId}**
- Use `lessonId: 1`

### 4. 📄 File Upload Testing

**POST /api/files/upload**
- Upload a test file (PDF, image, etc.)
- Set `lessonId: 1`
- Add description: "Test knowledge source"

**GET /api/files/lesson/{lessonId}**
- Use `lessonId: 1` to see uploaded files

### 5. 🎯 Exam Generation (Main Feature)

**POST /api/exams/generate**
```json
{
  "examTitle": "Test Exam - Mathematics",
  "subjectId": 1,
  "gradeId": 1,
  "lessonId": 1,
  "numberOfQuestions": 5,
  "difficultyLevel": "THONG_HIEU",
  "questionType": "MULTIPLE_CHOICE",
  "learningObjectiveIds": [1, 2],
  "format": "NORMAL",
  "includeExplanations": false,
  "saveToQuestionBank": true,
  "duration": 45,
  "description": "Test exam for demonstration"
}
```

**GET /api/exams/my-exams**
- View all your generated exams

**GET /api/exams/{id}**
- Get specific exam details using exam ID from previous response

## 📊 Available Test Data

The application initializes with comprehensive sample data:

### 👨‍🏫 Teachers (Login Accounts)
- **admin** / admin123 - Administrator
- **teacher1** / teacher123 - Nguyễn Văn An
- **teacher2** / teacher123 - Trần Thị Bình

### 📚 Subjects
- **ID 1**: Toán học (Mathematics)
- **ID 2**: Vật lí (Physics)
- **ID 3**: Hóa học (Chemistry)
- **ID 4**: Sinh học (Biology)
- **ID 5**: Ngữ văn (Literature)
- **ID 6**: Tiếng Anh (English)

### 🎓 Grades
- **ID 1**: Lớp 10 (Grade 10)
- **ID 2**: Lớp 11 (Grade 11)
- **ID 3**: Lớp 12 (Grade 12)

### 📖 Sample Lessons
**Mathematics (IDs 1-5):**
- Mệnh đề và tập hợp
- Hàm số bậc nhất và bậc hai
- Phương trình và hệ phương trình
- Bất phương trình bậc nhất và bậc hai
- Hình học không gian

**Physics (IDs 6-10):**
- Động học chất điểm
- Động lực học chất điểm
- Cân bằng và chuyển động quay
- Dao động cơ
- Sóng cơ và sóng âm

**Chemistry (IDs 11-15):**
- Cấu tạo nguyên tử
- Bảng tuần hoàn các nguyên tố hóa học
- Liên kết hóa học
- Phản ứng hóa học
- Dung dịch

### 🎯 Learning Objectives
- 3 objectives per lesson (45 total)
- Mix of recognition, understanding, and application levels

### ❓ Questions
- **90+ questions** across all lessons
- **Multiple Choice**: 3 per lesson (different difficulty levels)
- **Short Answer**: 2 per lesson
- **Essay**: 1 per lesson
- All linked to specific learning objectives

### 📄 Sample Exams
- Math midterm exam (90 minutes, 20 questions)
- Physics quiz (15 minutes, 5 questions)

## 🔧 API Testing Checklist

### ✅ Authentication
- [ ] Login with valid credentials
- [ ] Login with invalid credentials (should fail)
- [ ] Test protected endpoints without token (should fail)
- [ ] Test protected endpoints with valid token (should work)

### ✅ Subject Data
- [ ] Get all subjects with hierarchy
- [ ] Get grades by subject ID
- [ ] Get lessons by grade ID

### ✅ Learning Objectives
- [ ] Get objectives by lesson ID
- [ ] Create new custom objective
- [ ] Update existing objective
- [ ] Delete objective
- [ ] Search objectives by keyword

### ✅ Question Bank
- [ ] Filter questions with multiple criteria
- [ ] Get questions by subject
- [ ] Get questions by lesson
- [ ] Search questions by text
- [ ] Get question count by lesson

### ✅ File Management
- [ ] Upload file with lesson ID
- [ ] Get files by lesson
- [ ] Download file
- [ ] Delete file

### ✅ Exam Generation
- [ ] Generate exam with minimal parameters
- [ ] Generate exam with all parameters
- [ ] Generate exam with learning objectives
- [ ] Get my exams list
- [ ] Get specific exam by ID
- [ ] Delete exam

## 🐛 Common Issues & Solutions

### 401 Unauthorized
- **Issue**: JWT token expired or invalid
- **Solution**: Login again and update the Authorization header

### 400 Bad Request
- **Issue**: Invalid request parameters
- **Solution**: Check required fields and data types in the schema

### 500 Internal Server Error
- **Issue**: Server-side error (often missing Gemini API key)
- **Solution**: Check application logs and ensure all configuration is correct

## 📈 Advanced Testing

### Test Different Scenarios:
1. **Different Question Types**: `MULTIPLE_CHOICE`, `SHORT_ANSWER`, `ESSAY`
2. **Different Difficulty Levels**: `NHAN_BIET`, `THONG_HIEU`, `VAN_DUNG`
3. **Different Formats**: `NORMAL`, `MATHTYPE`, `LATEX`
4. **Various Question Counts**: 1-50 questions
5. **With/Without Learning Objectives**
6. **With/Without File Sources**

### Performance Testing:
- Generate multiple exams simultaneously
- Upload multiple files
- Test with large lesson data sets

## 📝 Notes for Development

- **Database**: H2 in-memory (resets on restart)
- **Default User**: admin/admin123
- **Sample Data**: Auto-initialized on startup
- **CORS**: Enabled for all origins (development only)
- **Security**: JWT-based authentication
- **File Upload**: Saved to `uploads/` directory

## 🎉 Success Indicators

You'll know the testing is successful when:
- ✅ All endpoints return appropriate responses
- ✅ Authentication flow works correctly
- ✅ File uploads/downloads work
- ✅ Exam generation completes (even without AI integration)
- ✅ Data relationships are maintained
- ✅ Error handling provides clear messages

Happy Testing! 🚀
# Exam Generator API - Spring Boot Backend

This is a comprehensive Spring Boot backend API for an AI-powered exam generation system that supports Vietnamese educational content. The system allows teachers to create exams, manage question banks, and organize learning materials.

## Features

- **JWT Authentication & Authorization**
- **AI-Powered Exam Generation** with Google Gemini integration
- **Question Bank Management** with advanced filtering
- **Learning Objectives Management**
- **File Upload & Knowledge Sources**
- **Subject/Grade/Lesson Hierarchy**
- **Multi-format Export** (DOCX, TEX, PDF)
- **Comprehensive API** for frontend integration

## Technology Stack

- **Spring Boot 3.2.0**
- **Spring Security** with JWT
- **Spring Data JPA** with Hibernate
- **H2 Database** (development) / **MySQL** (production)
- **Model Mapper** for DTO conversion
- **Apache POI** for document generation
- **Google Gemini AI** integration

## Project Structure

```
src/main/java/com/agai/examgen/
├── config/          # Configuration classes
├── controller/      # REST Controllers
├── dto/            # Data Transfer Objects
│   ├── request/    # Request DTOs
│   └── response/   # Response DTOs
├── entity/         # JPA Entities
├── repository/     # Data Access Layer
├── security/       # Security & JWT implementation
└── service/        # Business Logic Layer
```

## API Endpoints

### Authentication
- `POST /api/auth/login` - User login
- `POST /api/auth/register` - User registration

### Exam Management
- `POST /api/exams/generate` - Generate new exam
- `GET /api/exams/my-exams` - Get user's exams
- `GET /api/exams/{id}` - Get exam by ID
- `DELETE /api/exams/{id}` - Delete exam

### Question Bank
- `POST /api/question-bank/filter` - Filter questions
- `GET /api/question-bank/subject/{subjectId}` - Get questions by subject
- `GET /api/question-bank/lesson/{lessonId}` - Get questions by lesson
- `GET /api/question-bank/search` - Search questions

### Learning Objectives
- `GET /api/learning-objectives/lesson/{lessonId}` - Get objectives by lesson
- `POST /api/learning-objectives` - Create new objective
- `PUT /api/learning-objectives/{id}` - Update objective
- `DELETE /api/learning-objectives/{id}` - Delete objective

### Subject Data
- `GET /api/subject-data/subjects` - Get all subjects with hierarchy
- `GET /api/subject-data/subjects/{subjectId}/grades` - Get grades by subject
- `GET /api/subject-data/grades/{gradeId}/lessons` - Get lessons by grade

### File Management
- `POST /api/files/upload` - Upload file
- `POST /api/files/url` - Save URL source
- `GET /api/files/lesson/{lessonId}` - Get files by lesson
- `DELETE /api/files/{id}` - Delete file

## Database Schema

### Core Entities
- **Teacher** - User authentication and management
- **Subject** - Academic subjects (Math, Physics, etc.)
- **Grade** - Class levels (10, 11, 12)
- **Lesson** - Individual lessons within subjects/grades
- **Question** - Question bank with metadata
- **Exam** - Generated exams with content
- **LearningObjective** - Learning goals for lessons
- **KnowledgeSource** - Uploaded files and references

### Key Relationships
- Subject → Grade → Lesson (Hierarchy)
- Lesson → LearningObjectives (One-to-Many)
- Lesson → Questions (One-to-Many)
- Question → LearningObjectives (Many-to-Many)
- Teacher → Exams (One-to-Many)

## Configuration

### Environment Variables
```properties
# Database
DB_USERNAME=your_db_username
DB_PASSWORD=your_db_password

# JWT
JWT_SECRET=your_jwt_secret_key
JWT_EXPIRATION=86400000

# AI Service
GEMINI_API_KEY=your_gemini_api_key

# File Upload
APP_UPLOAD_DIR=uploads
```

### Application Properties
See `src/main/resources/application.yml` for full configuration.

## Getting Started

### Prerequisites
- Java 17 or higher
- Maven 3.6+
- MySQL (for production) or H2 (for development)

### Running the Application

1. **Clone the repository**
```bash
git clone <repository-url>
cd exam-generator
```

2. **Configure the database**
Edit `application.yml` for your database settings.

3. **Set environment variables**
Create a `.env` file or set environment variables for sensitive data.

4. **Run the application**
```bash
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

### Default Login
- Username: `admin`
- Password: `admin123`

## API Usage Examples

### Generate Exam
```bash
POST /api/exams/generate
Authorization: Bearer <jwt-token>
Content-Type: application/json

{
  "examTitle": "Đề kiểm tra 15 phút - Hàm số",
  "subjectId": 1,
  "gradeId": 1,
  "lessonId": 2,
  "numberOfQuestions": 5,
  "difficultyLevel": "THONG_HIEU",
  "questionType": "MULTIPLE_CHOICE",
  "learningObjectiveIds": [1, 2, 3],
  "format": "NORMAL",
  "saveToQuestionBank": true
}
```

### Filter Question Bank
```bash
POST /api/question-bank/filter
Authorization: Bearer <jwt-token>
Content-Type: application/json

{
  "subjectId": 1,
  "gradeId": 1,
  "questionType": "MULTIPLE_CHOICE",
  "level": "THONG_HIEU",
  "page": 0,
  "size": 20
}
```

## Security

The API uses JWT (JSON Web Tokens) for authentication. Include the token in the Authorization header:
```
Authorization: Bearer <your-jwt-token>
```

## Error Handling

All API responses follow a consistent format:
```json
{
  "status": "success|error",
  "message": "Description of the result",
  "data": null // or response data
}
```

## Testing

Run tests with:
```bash
mvn test
```

## Contributing

1. Fork the repository
2. Create a feature branch
3. Commit your changes
4. Push to the branch
5. Create a Pull Request

## License

This project is licensed under the MIT License.
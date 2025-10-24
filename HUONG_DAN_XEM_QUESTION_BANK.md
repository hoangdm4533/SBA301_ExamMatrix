# Hướng Dẫn Xem Câu Hỏi và Đáp Án Trong Question Bank

## 1. Xem Tất Cả Câu Hỏi Của Một Môn Học

### API Endpoint:
```
GET /api/question-bank/subject/{subjectId}
```

### Cách sử dụng trong Swagger:
1. Mở Swagger UI: `http://localhost:8080/swagger-ui.html`
2. Tìm section **question-bank-controller**
3. Chọn endpoint `GET /api/question-bank/subject/{subjectId}`
4. Nhấn "Try it out"
5. Nhập `subjectId` (ví dụ: 1 cho môn Toán)
6. Nhấn "Execute"

### Cách gọi bằng cURL:
```bash
curl -X 'GET' \
  'http://localhost:8080/api/question-bank/subject/1' \
  -H 'accept: */*' \
  -H 'Authorization: Bearer YOUR_JWT_TOKEN'
```

### Response bạn sẽ nhận được:
```json
{
  "status": "success",
  "message": "Questions retrieved successfully",
  "data": [
    {
      "id": 1,
      "questionText": "2 + 2 bằng bao nhiêu?",
      "questionType": "MULTIPLE_CHOICE",
      "level": "NHAN_BIET",
      "correctAnswer": "A",
      "explanation": "2 + 2 = 4 là phép cộng cơ bản",
      "lessonId": 1,
      "lessonTitle": "Phép cộng",
      "subjectId": 1,
      "subjectName": "Toán học",
      "gradeId": 1,
      "gradeName": "Lớp 10",
      "learningObjectives": [
        {
          "id": 1,
          "code": "TO10.01",
          "description": "Thực hiện phép cộng"
        }
      ],
      "options": [
        {
          "optionA": "4",
          "optionB": "3",
          "optionC": "5",
          "optionD": "6"
        }
      ],
      "usageCount": 5,
      "difficultyScore": 0.85,
      "createdAt": "2025-10-10T10:30:00",
      "createdByName": "dmh"
    }
  ]
}
```

## 2. Xem Câu Hỏi Theo Bài Học (Lesson)

### API Endpoint:
```
GET /api/question-bank/lesson/{lessonId}
```

### Cách sử dụng:
```bash
curl -X 'GET' \
  'http://localhost:8080/api/question-bank/lesson/1' \
  -H 'accept: */*' \
  -H 'Authorization: Bearer YOUR_JWT_TOKEN'
```

## 3. Tìm Kiếm Câu Hỏi Theo Từ Khóa

### API Endpoint:
```
GET /api/question-bank/search?keyword=phương trình
```

### Cách sử dụng:
```bash
curl -X 'GET' \
  'http://localhost:8080/api/question-bank/search?keyword=ph%C6%B0%C6%A1ng%20tr%C3%ACnh' \
  -H 'accept: */*' \
  -H 'Authorization: Bearer YOUR_JWT_TOKEN'
```

## 4. Lọc Câu Hỏi Theo Nhiều Tiêu Chí

### API Endpoint:
```
POST /api/question-bank/filter
```

### Request Body:
```json
{
  "subjectId": 1,
  "gradeId": 1,
  "lessonId": 1,
  "questionType": "MULTIPLE_CHOICE",
  "level": "THONG_HIEU",
  "keyword": "phương trình",
  "learningObjectiveIds": [1, 2, 3]
}
```

### Cách sử dụng trong Swagger:
1. Chọn endpoint `POST /api/question-bank/filter`
2. Nhấn "Try it out"
3. Nhập request body (có thể bỏ trống các trường không cần lọc)
4. Nhấn "Execute"

### Cách gọi bằng cURL:
```bash
curl -X 'POST' \
  'http://localhost:8080/api/question-bank/filter' \
  -H 'accept: */*' \
  -H 'Authorization: Bearer YOUR_JWT_TOKEN' \
  -H 'Content-Type: application/json' \
  -d '{
  "subjectId": 1,
  "gradeId": 1,
  "questionType": "MULTIPLE_CHOICE",
  "level": "THONG_HIEU"
}'
```

## 5. Xem Câu Hỏi Bằng React + Axios

### Ví dụ code React:

```javascript
import axios from 'axios';
import { useState, useEffect } from 'react';

function QuestionBankViewer() {
  const [questions, setQuestions] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);

  // Lấy token từ localStorage
  const token = localStorage.getItem('token');

  // Hàm lấy câu hỏi theo môn học
  const fetchQuestionsBySubject = async (subjectId) => {
    setLoading(true);
    try {
      const response = await axios.get(
        `http://localhost:8080/api/question-bank/subject/${subjectId}`,
        {
          headers: {
            'Authorization': `Bearer ${token}`
          }
        }
      );
      setQuestions(response.data.data);
      setError(null);
    } catch (err) {
      setError(err.message);
      console.error('Error fetching questions:', err);
    } finally {
      setLoading(false);
    }
  };

  // Hàm lọc câu hỏi
  const filterQuestions = async (filterData) => {
    setLoading(true);
    try {
      const response = await axios.post(
        'http://localhost:8080/api/question-bank/filter',
        filterData,
        {
          headers: {
            'Authorization': `Bearer ${token}`,
            'Content-Type': 'application/json'
          }
        }
      );
      setQuestions(response.data.data);
      setError(null);
    } catch (err) {
      setError(err.message);
      console.error('Error filtering questions:', err);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    // Tự động load câu hỏi môn Toán (subjectId = 1) khi component mount
    fetchQuestionsBySubject(1);
  }, []);

  if (loading) return <div>Đang tải...</div>;
  if (error) return <div>Lỗi: {error}</div>;

  return (
    <div className="question-bank-viewer">
      <h2>Ngân Hàng Câu Hỏi</h2>
      
      {/* Bộ lọc */}
      <div className="filters">
        <button onClick={() => fetchQuestionsBySubject(1)}>
          Xem Toán học
        </button>
        <button onClick={() => filterQuestions({
          subjectId: 1,
          level: 'THONG_HIEU',
          questionType: 'MULTIPLE_CHOICE'
        })}>
          Lọc câu hỏi Thông hiểu
        </button>
      </div>

      {/* Danh sách câu hỏi */}
      <div className="questions-list">
        {questions.map((question, index) => (
          <div key={question.id} className="question-card">
            <h3>Câu {index + 1}: {question.questionText}</h3>
            
            <div className="question-info">
              <p><strong>Môn:</strong> {question.subjectName}</p>
              <p><strong>Lớp:</strong> {question.gradeName}</p>
              <p><strong>Bài:</strong> {question.lessonTitle}</p>
              <p><strong>Độ khó:</strong> {question.level}</p>
              <p><strong>Loại:</strong> {question.questionType}</p>
            </div>

            {/* Hiển thị đáp án (nếu là trắc nghiệm) */}
            {question.options && question.options.length > 0 && (
              <div className="options">
                <p><strong>Các đáp án:</strong></p>
                <ul>
                  <li className={question.correctAnswer === 'A' ? 'correct' : ''}>
                    A. {question.options[0].optionA}
                  </li>
                  <li className={question.correctAnswer === 'B' ? 'correct' : ''}>
                    B. {question.options[0].optionB}
                  </li>
                  <li className={question.correctAnswer === 'C' ? 'correct' : ''}>
                    C. {question.options[0].optionC}
                  </li>
                  <li className={question.correctAnswer === 'D' ? 'correct' : ''}>
                    D. {question.options[0].optionD}
                  </li>
                </ul>
              </div>
            )}

            {/* Đáp án đúng */}
            <div className="correct-answer">
              <p><strong>Đáp án đúng:</strong> {question.correctAnswer}</p>
            </div>

            {/* Giải thích */}
            {question.explanation && (
              <div className="explanation">
                <p><strong>Giải thích:</strong> {question.explanation}</p>
              </div>
            )}

            {/* Mục tiêu học tập */}
            {question.learningObjectives && question.learningObjectives.length > 0 && (
              <div className="learning-objectives">
                <p><strong>Mục tiêu học tập:</strong></p>
                <ul>
                  {question.learningObjectives.map(lo => (
                    <li key={lo.id}>{lo.code}: {lo.description}</li>
                  ))}
                </ul>
              </div>
            )}

            <div className="stats">
              <p><strong>Số lần sử dụng:</strong> {question.usageCount}</p>
              <p><strong>Độ khó tính toán:</strong> {question.difficultyScore?.toFixed(2)}</p>
            </div>
          </div>
        ))}
      </div>
    </div>
  );
}

export default QuestionBankViewer;
```

### CSS cho component:

```css
.question-bank-viewer {
  padding: 20px;
}

.filters {
  margin-bottom: 20px;
}

.filters button {
  margin-right: 10px;
  padding: 10px 20px;
  background-color: #007bff;
  color: white;
  border: none;
  border-radius: 5px;
  cursor: pointer;
}

.filters button:hover {
  background-color: #0056b3;
}

.questions-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.question-card {
  border: 1px solid #ddd;
  border-radius: 8px;
  padding: 20px;
  background-color: #f9f9f9;
}

.question-card h3 {
  color: #333;
  margin-bottom: 15px;
}

.question-info {
  background-color: #e9ecef;
  padding: 10px;
  border-radius: 5px;
  margin-bottom: 15px;
}

.options ul {
  list-style: none;
  padding: 0;
}

.options li {
  padding: 8px;
  margin: 5px 0;
  background-color: white;
  border: 1px solid #ddd;
  border-radius: 4px;
}

.options li.correct {
  background-color: #d4edda;
  border-color: #28a745;
  font-weight: bold;
}

.correct-answer {
  background-color: #d4edda;
  padding: 10px;
  border-radius: 5px;
  margin: 10px 0;
  font-weight: bold;
  color: #155724;
}

.explanation {
  background-color: #fff3cd;
  padding: 10px;
  border-radius: 5px;
  margin: 10px 0;
}

.learning-objectives {
  background-color: #d1ecf1;
  padding: 10px;
  border-radius: 5px;
  margin: 10px 0;
}

.stats {
  margin-top: 15px;
  padding-top: 15px;
  border-top: 1px solid #ddd;
  color: #666;
  font-size: 0.9em;
}
```

## 6. Các Loại Câu Hỏi (QuestionType)

- `MULTIPLE_CHOICE`: Trắc nghiệm
- `TRUE_FALSE`: Đúng/Sai
- `SHORT_ANSWER`: Câu trả lời ngắn
- `ESSAY`: Tự luận

## 7. Các Mức Độ (Level)

- `NHAN_BIET`: Nhận biết
- `THONG_HIEU`: Thông hiểu
- `VAN_DUNG`: Vận dụng
- `VAN_DUNG_CAO`: Vận dụng cao

## 8. Lưu Ý Quan Trọng

### Xác thực (Authentication):
- Tất cả các API đều yêu cầu JWT token
- Thêm header: `Authorization: Bearer YOUR_JWT_TOKEN`
- Lấy token sau khi login thành công

### CORS:
- API đã được cấu hình cho phép CORS từ `http://localhost:3000`
- Nếu frontend chạy port khác, cần cập nhật cấu hình CORS

### Dữ liệu trong Response:
- **questionText**: Nội dung câu hỏi
- **options**: Các đáp án A, B, C, D (nếu là trắc nghiệm)
- **correctAnswer**: Đáp án đúng (A, B, C, hoặc D)
- **explanation**: Giải thích đáp án
- **learningObjectives**: Các mục tiêu học tập liên quan
- **usageCount**: Số lần câu hỏi được sử dụng trong đề thi
- **difficultyScore**: Độ khó tính toán từ kết quả làm bài

## 9. Ví Dụ Thực Tế

### Để xem tất cả câu hỏi môn Toán:
```bash
# 1. Login để lấy token
curl -X 'POST' \
  'http://localhost:8080/api/auth/login' \
  -H 'Content-Type: application/json' \
  -d '{"username": "dmh", "password": "123456"}'

# 2. Sử dụng token để lấy câu hỏi
curl -X 'GET' \
  'http://localhost:8080/api/question-bank/subject/1' \
  -H 'Authorization: Bearer eyJhbGci...'
```

### Để lọc câu hỏi Toán lớp 10, độ khó Thông hiểu:
```bash
curl -X 'POST' \
  'http://localhost:8080/api/question-bank/filter' \
  -H 'Authorization: Bearer eyJhbGci...' \
  -H 'Content-Type: application/json' \
  -d '{
  "subjectId": 1,
  "gradeId": 1,
  "level": "THONG_HIEU"
}'
```

## 10. Khắc Phục Sự Cố

### Nếu nhận 403 Forbidden:
- Kiểm tra token có đúng không
- Kiểm tra token có hết hạn không (token có hiệu lực 24 giờ)
- Login lại để lấy token mới

### Nếu không có dữ liệu:
- Kiểm tra database có câu hỏi không
- Chạy DataInitializer để khởi tạo dữ liệu mẫu
- Kiểm tra subjectId, lessonId có tồn tại không

### Nếu options là null:
- Câu hỏi có thể không phải loại trắc nghiệm
- Kiểm tra questionType của câu hỏi


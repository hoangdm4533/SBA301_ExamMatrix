# Login Credentials & Swagger Access Guide

## 🔐 Default User Accounts

The system automatically creates the following accounts when you first start the application:

### Admin Account
- **Username:** `admin`
- **Password:** `admin123`
- **Full Name:** Administrator
- **Email:** admin@exam.com

### Teacher Account 1
- **Username:** `teacher1`
- **Password:** `teacher123`
- **Full Name:** Nguyễn Văn An
- **Email:** teacher1@exam.com

### Teacher Account 2
- **Username:** `teacher2`
- **Password:** `teacher123`
- **Full Name:** Trần Thị Bình
- **Email:** teacher2@exam.com

---

## 📚 Swagger API Documentation Access

### Swagger UI URLs
Access Swagger UI documentation at any of these URLs (no authentication required):
- **Primary URL:** http://localhost:8080/swagger-ui/index.html
- **Alternative URL:** http://localhost:8080/swagger-ui.html

### API Docs JSON
- **OpenAPI 3.0 Spec:** http://localhost:8080/v3/api-docs

---

## 🔑 How to Use APIs in Swagger

1. **Access Swagger UI** at http://localhost:8080/swagger-ui/index.html
2. **Login to get JWT token:**
   - Click on `POST /api/auth/login` endpoint
   - Click "Try it out"
   - Enter credentials:
     ```json
     {
       "username": "admin",
       "password": "admin123"
     }
     ```
   - Execute and copy the `token` from the response

3. **Authorize in Swagger:**
   - Click the "Authorize" button (🔓 icon) at the top right
   - Enter: `Bearer YOUR_TOKEN_HERE` (replace YOUR_TOKEN_HERE with the actual token)
   - Click "Authorize" then "Close"

4. **Now you can test all protected endpoints!**

---

## 🚀 Quick Start

1. **Start MySQL Docker Container:**
   ```bash
   docker-compose up -d
   ```

2. **Run the Application:**
   ```bash
   mvnw spring-boot:run
   ```
   Or from IntelliJ IDEA, run the `ExamGenApplication` class

3. **Access Swagger:** http://localhost:8080/swagger-ui/index.html

4. **Login using the credentials above**

---

## 📝 Notes

- JWT tokens expire after **24 hours** (86400000 milliseconds)
- The application runs on port **8080** by default
- MySQL runs on port **3306** (Docker container)
- Database name: `exam_sba`
- Database password: `12345`

---

## ⚠️ Troubleshooting

### If Swagger still asks for login:
1. Clear browser cache and cookies
2. Restart the Spring Boot application
3. Try accessing http://localhost:8080/swagger-ui/index.html in an incognito window
4. Make sure the application started successfully (check console logs)

### If you can't connect to MySQL:
1. Check Docker container is running: `docker ps`
2. Start Docker container: `docker-compose up -d`
3. Check MySQL logs: `docker logs exam_mysql`


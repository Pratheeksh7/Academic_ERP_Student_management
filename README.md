# Academic ERP – Modify Student Details

**Use case:** Modify all details of a student, including the **roll number**, the **photograph** (saved as a file, not a BLOB) and the **domain** (drop-down selection), and update all referenced tables accordingly.

| Layer | Technology |
|---|---|
| Frontend | React 18 + Vite, React Router, `@react-oauth/google` |
| Backend | Spring Boot 3.4 (Java 17+): Spring Web, Spring Data JPA (Hibernate), Bean Validation, Spring Security OAuth2 Resource Server |
| Database | MySQL 8 (scripts in `database/`) |
| Auth | Google OAuth sign-in. RBAC: **Admin** = employee in the *Admin* department, **Normal User** = student |

---

## 1. Features

**Admin** (Google account listed in `employees`, department *Admin*)
- Lists and searches students by roll number, name or email, and filters by domain.
- Modifies every field of a student:
  - roll number, first and last name, email, CGPA, total credits, graduation year
  - **Domain** (drop-down, from `domains`), **Specialisation** (drop-down), **Placement** (drop-down)
  - **Photograph**: upload a JPG/PNG of up to 2 MB, or remove it. The file goes to `backend/uploads/`, and only its path goes into `students.photograph_path`.
- After saving, sees a summary of exactly what changed.

**Normal User** (Google account listed in `students`)
- Sees their own profile, read-only.
- Is refused admin pages (403 from the API, plus an "Access denied" page in the UI).

**Unregistered Google account:** signed out with the message "not registered in the ERP".

### How "update all referenced tables" works
- `students` refers to `domains`, `specialisation` and `placement`. All three foreign keys are changed together in **one transaction**, after these checks:
  - **Domain:** must exist, and the new domain must have a free seat (`capacity`).
  - **Specialisation:** must exist.
  - **Placement:** must exist, the student's CGPA must be at least `minimum_grade`, and a new placement must have a vacancy (`intake`).
- The rest of the ERP (Student_Courses, Hostel, Alumni, Student_Payment …) refers to `students.student_id`, **not** the roll number. A roll-number change therefore keeps all those rows linked to the same student automatically.
- **Photograph:** the new file is saved first. After **commit** the old file is deleted. On **rollback** the new file is deleted.

---

## 2. Setup

### 2.1 Prerequisites
Java 17+, Maven 3.8+, Node 18+, MySQL 8.0.16+, and two Google accounts (one for Admin, one for Normal User).

### 2.2 Google OAuth client
1. Go to https://console.cloud.google.com and create a project.
2. Open **APIs & Services → OAuth consent screen**: choose *External*, fill in the app name, and add **both** of your Google accounts as *Test users*.
3. Open **APIs & Services → Credentials → Create credentials → OAuth client ID**:
   - Application type: **Web application**
   - Authorized JavaScript origins: `http://localhost:5173` **and** `http://localhost`
   - No redirect URI is needed.
4. Copy the **Client ID** (`xxxx.apps.googleusercontent.com`). No client secret is needed.

### 2.3 Database
Open `database/insert_data.sql` and **put your two Gmail addresses** in the first lines:
```sql
SET @admin_email   = 'your.admin.account@gmail.com';    -- becomes ADMIN
SET @student_email = 'your.student.account@gmail.com';  -- becomes USER (student MT2026073)
```
Then run the three scripts in order:
```bash
cd database
mysql -u root -p < create_tables.sql
mysql -u root -p < alter_tables.sql
mysql -u root -p < insert_data.sql
```
Re-run all three at any time to reset the data.

### 2.4 Backend
In `backend/src/main/resources/application.properties` set your MySQL password and the Client ID (or use the environment variables `DB_PASSWORD` and `GOOGLE_CLIENT_ID`):
```properties
spring.datasource.password=your_mysql_password
app.google.client-id=xxxx.apps.googleusercontent.com
```
```bash
cd backend
mvn spring-boot:run          # http://localhost:8080
```

### 2.5 Frontend
```bash
cd frontend
cp .env.example .env         # then paste the same Client ID into VITE_GOOGLE_CLIENT_ID
npm install
npm run dev                  # http://localhost:5173
```
Vite forwards `/api` and `/uploads` to the backend.

---

## 3. Demo script (viva)

### a) Normal flow
1. Sign in with the **admin** Google account. The Students list opens.
2. Click **Modify** on *MT2026073*. Change the roll number to `MT2026173`, pick a different **Domain** from the drop-down (e.g. *M.Tech ECE – 2026*), upload a photograph, and save.
3. The green summary lists every change. The new photo is shown, and *Photograph path* reads `uploads/<uuid>.jpg`. In MySQL, `SELECT photograph_path FROM students` shows a path, not a BLOB.
4. Sign out and sign in with the **student** account. *My Profile* shows the updated details (read-only).

### b) Exception flows (each one is shown under the right field; none is a 500)
| Try this | Result |
|---|---|
| Roll number `MT2026001` (belongs to Aarav) | 409 – roll number already assigned |
| Email `diya.patel@iiitb.ac.in` | 409 – email already used |
| Domain **M.Tech AI – 2026** (capacity 2, already full) | 409 – domain is full |
| Placement **Google – Software Engineer** with CGPA 3.45 (min 3.50) | 400 – CGPA below minimum grade |
| Placement Google with CGPA 3.60 (intake 1 already filled) | 409 – no vacancy |
| CGPA `4.5`, credits `-1`, year `1990`, empty first name | 400 – field-level messages |
| Upload a `.pdf`, a renamed text file, or a file over 2 MB | 400/413 – photograph error |
| Student account opens `http://localhost:5173/students` | "Access denied". The API returns 403. |
| Google account not in the database | Signed out with "not registered in the ERP" |
| Token expires (1 hour) | 401 → signed out with "please sign in again" |
| Open `/students/999/edit` | 404 – no student with id 999 |
| Stop MySQL and save | Clear error message (handled) |

### c) Google OAuth + roles
- Admin login → *Admin* badge, Students menu.
- Student login → *Student* badge, My Profile menu only.
- To make another employee an admin: `UPDATE employees SET department = 1 WHERE email = '...';`

---

## 4. Where to change things (viva question 3d)

| If you want to… | Change here |
|---|---|
| Add or rename a student field | `database/create_tables.sql` (or an `alter_*.sql`) → `entity/Student.java` → `dto/StudentUpdateRequest.java` (+ validation) → `dto/StudentResponse.java` → `mapper/StudentMapper.java` → `service/StudentService.update()` → `frontend/src/pages/StudentForm.jsx` and `components/StudentProfile.jsx` |
| Change a validation rule (e.g. CGPA out of 10) | `dto/StudentUpdateRequest.java` (annotations) + `alter_tables.sql` CHECK + `validate()` in `StudentForm.jsx` |
| Add a business rule on update (e.g. graduation year ≥ batch) | `service/StudentService.update()` – throw `ApiException.badField(...)` |
| Change the domain drop-down text or values | Data: `domains` table. Label: `domainLabel()` in `frontend/src/api.js`. Query: `DomainRepo` |
| Add another drop-down | Repo + DTO + `StudentService.lookups()` → `LookupsResponse` → `StudentForm.jsx` |
| Change photo rules (size/type/folder) | `service/PhotoStorageService.java`, `spring.servlet.multipart.*` and `app.upload-dir` in `application.properties`, `MAX_PHOTO_BYTES` in `StudentForm.jsx` |
| Change who is Admin | `service/RoleService.java` + `app.security.admin-department` |
| Change what each role can access | `config/SecurityConfig.java` (`authorizeHttpRequests`) + routes in `frontend/src/App.jsx` (`RequireRole`) |
| Add a new endpoint | `controller/` → `service/` → `repo/` (+ DTO), then `frontend/src/api.js` |
| Change error messages / status codes | `exception/GlobalExceptionHandler.java`, `exception/ApiException.java`, `security/JsonSecurityErrorHandler.java` |
| Switch database | `application.properties` (URL, driver), `pom.xml` (driver dependency), SQL scripts |

### Request flow
```
React page ─ api.js (Bearer Google ID token) ─▶ SecurityConfig (verify token → RoleService → ROLE_ADMIN/USER)
   ─▶ StudentController ─▶ StudentService (@Transactional, checks) ─▶ StudentRepo/DomainRepo/... (JPA) ─▶ MySQL
                                    └─▶ PhotoStorageService (file on disk, path in DB)
errors ─▶ GlobalExceptionHandler ─▶ { status, message, fieldErrors } ─▶ shown under the form field
```

---

## 5. Project structure
```
database/  create_tables.sql · alter_tables.sql · insert_data.sql
backend/src/main/java/com/iiitb/erp/
  config/      SecurityConfig (OAuth + RBAC + CORS), WebConfig (/uploads)
  controller/  AuthController, StudentController (admin), MyProfileController (user)
  dto/         request/response records, ErrorResponse
  entity/      Student, Domain, Specialisation, Placement, Organisation, Employee, Department
  exception/   ApiException, GlobalExceptionHandler
  mapper/      StudentMapper (entity → DTO)
  repo/        Spring Data JPA repositories
  security/    GoogleJwtAuthenticationConverter, JsonSecurityErrorHandler, Role
  service/     StudentService (update use case), PhotoStorageService, RoleService
frontend/src/
  api.js · App.jsx · auth/(AuthContext, RequireRole) · components/ · pages/(Login, StudentList, StudentDetail, StudentForm, MyProfile)
```

## 6. REST API
| Method | URL | Role | Purpose |
|---|---|---|---|
| GET | `/api/auth/me` | any signed-in | Email, name and role |
| GET | `/api/me/profile` | USER | Own student record |
| GET | `/api/students?search=&domainId=` | ADMIN | Search students |
| GET | `/api/students/{id}` | ADMIN | One student |
| **PUT** | **`/api/students/{id}`** (multipart) | **ADMIN** | **Modify all details** |
| GET | `/api/lookups` | ADMIN | Domain / specialisation / placement drop-downs |
| GET | `/uploads/{file}` | public | Photograph file (random UUID name) |

PUT fields: `rollNumber, firstName, lastName, email, cgpa, totalCredits, graduationYear, domainId, specialisationId?, placementId?, removePhotograph, photograph (file)?`

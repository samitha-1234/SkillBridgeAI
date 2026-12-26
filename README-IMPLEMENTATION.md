# SkillBridgeAI – updated project

## New functionality

### 1. Resume-based job recommendations
- A student uploads a PDF resume.
- PDFBox extracts its text.
- When `GEMINI_API_KEY` is configured, Gemini AI identifies skills from the resume.
- The application compares those extracted skills with each job's `requiredSkills` value and calculates a transparent percentage match.
- The page shows matched skills, missing skills and a short explanation.
- If no Gemini key is configured or the API is unavailable, the application uses a clearly labelled local keyword-matching fallback. Do not describe this fallback as AI.

### 2. Career-based course recommendations
- The student's career goal and profile skills are read from the student profile. Skills saved in the separate My Skills page are also included.
- The application maps supported career goals to expected skills, identifies gaps and recommends courses tagged with those skills.
- Students choose whether to enroll; recommendations never enroll them automatically.
- The profile can now be updated, so changing the career goal refreshes recommendations.

## Setup

Requirements: Java 21 and Maven (or use the included `mvnw.cmd` on Windows).

1. Extract the ZIP.
2. Open the project folder in IntelliJ IDEA or VS Code.
3. Configure the AI key in your environment before starting the app:
   - Windows PowerShell: `$env:GEMINI_API_KEY="YOUR_NEW_GEMINI_API_KEY"`
   - Optional model override: `$env:GEMINI_MODEL="gemini-3.8-flash"`
   - Command Prompt: `set GEMINI_API_KEY=YOUR_NEW_GEMINI_API_KEY`
   - macOS/Linux: `export GEMINI_API_KEY="YOUR_NEW_GEMINI_API_KEY"`
4. For email notifications, set `MAIL_USERNAME` and `MAIL_PASSWORD` environment variables if email is used. They are intentionally not stored in source code.
5. Run `mvnw.cmd spring-boot:run` on Windows, or `./mvnw spring-boot:run` on macOS/Linux.
6. Open `http://localhost:8080`.

The project uses the existing H2 file database. Existing data is not deleted by this update; Hibernate updates the schema to add the `skills_covered` course column.

## Important configuration/security note

The original uploaded project contained a Gmail app password directly in `application.properties`. It has been removed from this updated source. Revoke that exposed app password in the Google Account that owns it and create a replacement if email sending is needed. Store the replacement only in `MAIL_PASSWORD`; do not commit it to Git or share it in ZIP files.

## How to get useful recommendations

- Add jobs as an administrator and enter comma-separated `requiredSkills` such as `Java, Spring Boot, SQL, REST API`.
- Complete/update the student profile with a career goal such as `Java Developer`, `Full Stack Developer`, `Frontend Developer`, `Backend Developer`, `Data Analyst`, `Python Developer`, or `Software Tester`.
- Keep profile skills current, e.g. `Java, SQL, HTML, CSS`.
- Course recommendations use each course's `skillsCovered` metadata. New course rows should have that field populated with comma-separated skill names.

## AI behavior

Gemini 3.8 Flash is used for extracting skills from the uploaded resume (the model can be changed through `GEMINI_MODEL`). Resume text is sent to Google Gemini when the API key is configured; only enable this if you are comfortable sending the resume content to that external AI service. The match percentage is computed deterministically from the extracted skill list and job-required skills, so the result is explainable and repeatable. This is a hybrid AI + rule-based matching flow, not a trained machine-learning model.

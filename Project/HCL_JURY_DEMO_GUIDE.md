# HCL Jury Demo Guide

## Project

The Online Examination & Assessment Platform is a web application for managing online examinations. It has three user roles: Admin, Faculty and Student.

## Technology Used

- Java 21 and Spring Boot
- React and Vite
- MySQL and Flyway
- Spring Security and JWT
- Railway hosting

## Main Features

- Admin manages users and academic batches.
- Faculty manages the question bank and creates examinations.
- Examinations can be assigned to a batch or individual students.
- Students attend timed examinations.
- Answers are saved while the examination is in progress.
- Students can resume an attempt after refreshing the page.
- Expired attempts are submitted automatically.
- Faculty evaluates attempts, publishes results and views reports.

## Suggested Demo Flow

### 1. Open the Application

Open the [login portal](https://frontend-production-b262781e.up.railway.app/login). Show the separate Admin, Faculty and Student login options.

### 2. Admin

Sign in with the administrator account provided for the demonstration.

Show:
- Dashboard summary
- User Management
- Faculty account creation
- Batch Management

Admin and Faculty accounts are created by an administrator. They do not use public student registration.

### 3. Faculty

Sign in using the demonstration Faculty account.

Show:
- Question Bank
- MCQ, multiple-select and true/false question types
- CSV question import
- Examination creation and scheduling
- The minimum 10-question publishing rule
- Batch or individual student assignment

### 4. Student

Sign in with a student account that has an assigned examination.

Show:
- Assigned examinations
- Examination instructions
- Countdown timer
- Answering questions
- Mark for Review
- Saving an answer
- Refreshing the page and resuming the attempt
- Submitting the examination

### 5. Results

Sign in again as Faculty.

Show:
- Attempt evaluation
- Result publishing
- Section and question analytics
- CSV report download

If time permits, sign in as the Student and show the published result and answer review.

## Live Links

- [Portal selection](https://frontend-production-b262781e.up.railway.app/login)
- [Admin login](https://frontend-production-b262781e.up.railway.app/admin/login)
- [Faculty login](https://frontend-production-b262781e.up.railway.app/faculty/login)
- [Student login](https://frontend-production-b262781e.up.railway.app/student/login)
- [Backend health](https://backend-production-6d48ffbc.up.railway.app/actuator/health)
- [Swagger UI](https://backend-production-6d48ffbc.up.railway.app/swagger-ui/index.html)

Use the actual demonstration accounts supplied privately. Do not store passwords in this repository.

## Email OTP Status

Email OTP verification is present in the latest repository source, including the V5 database migration. At the last production check on 17 December 2026, the live database was still at V4 and the updated application had not yet been deployed. Do not demonstrate OTP as a live feature until deployment and real email verification have been completed.

## Known Limitations

- Automatic grading supports MCQ, multiple-select and true/false questions.
- Essay grading is not included.
- Webcam or browser-tab proctoring is not included.
- Large-scale external load testing has not been completed.

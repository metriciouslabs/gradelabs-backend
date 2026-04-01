-- Users table
CREATE TABLE IF NOT EXISTS users (
                                     id INTEGER PRIMARY KEY AUTOINCREMENT,
                                     email TEXT UNIQUE NOT NULL,
                                     password TEXT NOT NULL,
                                     first_name TEXT NOT NULL,
                                     last_name TEXT NOT NULL,
                                     role TEXT NOT NULL,
                                     created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
                                     updated_at DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- Schools
CREATE TABLE IF NOT EXISTS schools (
                                       id INTEGER PRIMARY KEY AUTOINCREMENT,
                                       name TEXT NOT NULL,
                                       email TEXT UNIQUE NOT NULL,
                                       password TEXT NOT NULL,
                                       principal_name TEXT NOT NULL,
                                       address TEXT,
                                       registration_id TEXT UNIQUE,
                                       created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
                                       updated_at DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- Teachers
CREATE TABLE IF NOT EXISTS teachers (
                                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                                        user_id INTEGER NOT NULL,
                                        school_id INTEGER NOT NULL,
                                        salary DECIMAL(10,2),
    specialization_subject TEXT,
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (school_id) REFERENCES schools(id)
    );

-- TeacherPreviousSchools
CREATE TABLE IF NOT EXISTS teacher_previous_schools (
                                                        teacher_id INTEGER NOT NULL,
                                                        school_name TEXT NOT NULL,
                                                        FOREIGN KEY (teacher_id) REFERENCES teachers(id)
    );

-- Classes
CREATE TABLE IF NOT EXISTS classes (
                                       id INTEGER PRIMARY KEY AUTOINCREMENT,
                                       school_id INTEGER NOT NULL,
                                       name TEXT NOT NULL,
                                       section TEXT,
                                       FOREIGN KEY (school_id) REFERENCES schools(id)
    );

-- Students
CREATE TABLE IF NOT EXISTS students (
                                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                                        user_id INTEGER NOT NULL,
                                        roll_number TEXT NOT NULL,
                                        father_name TEXT,
                                        mother_name TEXT,
                                        parent_contact TEXT,
                                        parent_email TEXT,
                                        class_id INTEGER NOT NULL,
                                        fees_paid DECIMAL(10,2) DEFAULT 0,
    fees_total DECIMAL(10,2) DEFAULT 0,
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (class_id) REFERENCES classes(id)
    );

-- Subjects
CREATE TABLE IF NOT EXISTS subjects (
                                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                                        name TEXT NOT NULL,
                                        description TEXT
);

-- Chapters
CREATE TABLE IF NOT EXISTS chapters (
                                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                                        subject_id INTEGER,
                                        name TEXT NOT NULL,
                                        order_index INTEGER,
                                        FOREIGN KEY (subject_id) REFERENCES subjects(id)
    );

-- ClassSubjectMapping
CREATE TABLE IF NOT EXISTS class_subject_mapping (
                                                     class_id INTEGER NOT NULL,
                                                     subject_id INTEGER NOT NULL,
                                                     PRIMARY KEY (class_id, subject_id),
    FOREIGN KEY (class_id) REFERENCES classes(id),
    FOREIGN KEY (subject_id) REFERENCES subjects(id)
    );

-- Exams
CREATE TABLE IF NOT EXISTS exams (
                                     id INTEGER PRIMARY KEY AUTOINCREMENT,
                                     name TEXT NOT NULL,
                                     class_id INTEGER NOT NULL,
                                     subject_id INTEGER NOT NULL,
                                     date DATE,
                                     FOREIGN KEY (class_id) REFERENCES classes(id),
    FOREIGN KEY (subject_id) REFERENCES subjects(id)
    );

-- Marks
CREATE TABLE IF NOT EXISTS marks (
                                     id INTEGER PRIMARY KEY AUTOINCREMENT,
                                     student_id INTEGER NOT NULL,
                                     exam_id INTEGER NOT NULL,
                                     chapter_id INTEGER,
                                     marks_obtained DECIMAL(5,2),
    max_marks DECIMAL(5,2),
    FOREIGN KEY (student_id) REFERENCES students(id),
    FOREIGN KEY (exam_id) REFERENCES exams(id),
    FOREIGN KEY (chapter_id) REFERENCES chapters(id)
    );

-- Attendance
CREATE TABLE IF NOT EXISTS attendance (
                                          id INTEGER PRIMARY KEY AUTOINCREMENT,
                                          student_id INTEGER,
                                          teacher_id INTEGER,
                                          date DATE NOT NULL,
                                          status TEXT NOT NULL CHECK(status IN ('PRESENT','ABSENT','HOLIDAY','LEAVE')),
    FOREIGN KEY (student_id) REFERENCES students(id),
    FOREIGN KEY (teacher_id) REFERENCES teachers(id)
    );

-- Events
CREATE TABLE IF NOT EXISTS events (
                                      id INTEGER PRIMARY KEY AUTOINCREMENT,
                                      title TEXT NOT NULL,
                                      description TEXT,
                                      type TEXT NOT NULL,
                                      start_date DATETIME NOT NULL,
                                      end_date DATETIME NOT NULL,
                                      max_participants INTEGER,
                                      posted_by INTEGER NOT NULL,
                                      school_id INTEGER NOT NULL,
                                      created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
                                      FOREIGN KEY (posted_by) REFERENCES users(id),
    FOREIGN KEY (school_id) REFERENCES schools(id)
    );

-- Event Registrations
CREATE TABLE IF NOT EXISTS event_registrations (
                                                   id INTEGER PRIMARY KEY AUTOINCREMENT,
                                                   event_id INTEGER NOT NULL,
                                                   student_id INTEGER NOT NULL,
                                                   registered_at DATETIME DEFAULT CURRENT_TIMESTAMP,
                                                   status TEXT DEFAULT 'PENDING',
                                                   FOREIGN KEY (event_id) REFERENCES events(id),
    FOREIGN KEY (student_id) REFERENCES students(id)
    );

-- Password Reset Tokens
CREATE TABLE IF NOT EXISTS password_reset_tokens (
                                                     id INTEGER PRIMARY KEY AUTOINCREMENT,
                                                     user_id INTEGER NOT NULL,
                                                     token TEXT NOT NULL,
                                                     expiry_date DATETIME NOT NULL,
                                                     used BOOLEAN DEFAULT FALSE,
                                                     FOREIGN KEY (user_id) REFERENCES users(id)
    );
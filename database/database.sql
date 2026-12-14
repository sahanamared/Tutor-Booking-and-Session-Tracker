-- =====================================================================
--  Tutor Booking and Session Tracker  -  MySQL 8.x
--  Sample logins (passwords are PBKDF2-hashed below):
--    admin   : admin@tutorbooking.com / admin123
--    tutors  : anita.sharma@tutor.com ... / tutor123
--    learners: aarav.kumar@learner.com ... / learner123
-- =====================================================================
CREATE DATABASE IF NOT EXISTS tutor_booking_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE tutor_booking_db;

DROP TABLE IF EXISTS sessions;
DROP TABLE IF EXISTS tutor_availability;
DROP TABLE IF EXISTS learners;
DROP TABLE IF EXISTS tutors;
DROP TABLE IF EXISTS admin;

CREATE TABLE admin (
    admin_id   INT AUTO_INCREMENT PRIMARY KEY,
    username   VARCHAR(50)  NOT NULL UNIQUE,
    email      VARCHAR(100) NOT NULL UNIQUE,
    password   VARCHAR(255) NOT NULL
) ENGINE=InnoDB;

CREATE TABLE tutors (
    tutor_id         INT AUTO_INCREMENT PRIMARY KEY,
    full_name        VARCHAR(100)  NOT NULL,
    email            VARCHAR(100)  NOT NULL UNIQUE,
    password         VARCHAR(255)  NOT NULL,
    phone            VARCHAR(15)   NOT NULL,
    qualification    VARCHAR(150)  NOT NULL,
    specialization   VARCHAR(255)  NOT NULL,
    experience_years INT           NOT NULL DEFAULT 0,
    hourly_rate      DECIMAL(10,2) NOT NULL,
    bio              TEXT,
    availability     VARCHAR(255),
    created_at       TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_tutor_rate CHECK (hourly_rate > 0),
    CONSTRAINT chk_tutor_exp  CHECK (experience_years >= 0)
) ENGINE=InnoDB;

CREATE TABLE learners (
    learner_id        INT AUTO_INCREMENT PRIMARY KEY,
    full_name         VARCHAR(100) NOT NULL,
    email             VARCHAR(100) NOT NULL UNIQUE,
    password          VARCHAR(255) NOT NULL,
    phone             VARCHAR(15)  NOT NULL,
    education_level   VARCHAR(50)  NOT NULL,
    preferred_subject VARCHAR(100),
    created_at        TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE tutor_availability (
    availability_id INT AUTO_INCREMENT PRIMARY KEY,
    tutor_id        INT NOT NULL,
    day_of_week     ENUM('Monday','Tuesday','Wednesday','Thursday','Friday','Saturday','Sunday') NOT NULL,
    start_time      TIME NOT NULL,
    end_time        TIME NOT NULL,
    CONSTRAINT fk_avail_tutor FOREIGN KEY (tutor_id) REFERENCES tutors(tutor_id) ON DELETE CASCADE,
    CONSTRAINT chk_avail_time CHECK (end_time > start_time),
    INDEX idx_avail_tutor (tutor_id, day_of_week)
) ENGINE=InnoDB;

CREATE TABLE sessions (
    session_id     INT AUTO_INCREMENT PRIMARY KEY,
    tutor_id       INT NOT NULL,
    learner_id     INT NOT NULL,
    subject        VARCHAR(100)  NOT NULL,
    session_date   DATE          NOT NULL,
    start_time     TIME          NOT NULL,
    end_time       TIME          NOT NULL,
    duration       INT           NOT NULL COMMENT 'minutes',
    total_amount   DECIMAL(10,2) NOT NULL,
    session_status ENUM('Pending','Approved','Rejected','Completed','Cancelled') NOT NULL DEFAULT 'Pending',
    booking_date   TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    remarks        VARCHAR(500),
    CONSTRAINT fk_sess_tutor   FOREIGN KEY (tutor_id)   REFERENCES tutors(tutor_id)     ON DELETE CASCADE,
    CONSTRAINT fk_sess_learner FOREIGN KEY (learner_id) REFERENCES learners(learner_id) ON DELETE CASCADE,
    CONSTRAINT chk_sess_time CHECK (end_time > start_time AND duration > 0),
    INDEX idx_sess_tutor_date   (tutor_id, session_date),
    INDEX idx_sess_learner_date (learner_id, session_date),
    INDEX idx_sess_status       (session_status)
) ENGINE=InnoDB;

-- ---------------------------- SAMPLE DATA ----------------------------
INSERT INTO admin (username, email, password) VALUES
('admin', 'admin@tutorbooking.com', '65536:aebacb3f2f4368f4220e7afd7124d064:ba97bb36fc4c40010956ed62f44a92ac0630a2e9186c277e6790c2cb4657b272');

INSERT INTO tutors (full_name, email, password, phone, qualification, specialization, experience_years, hourly_rate, bio, availability) VALUES
('Dr. Anita Sharma', 'anita.sharma@tutor.com', '65536:e86f0fe9f09396cba512a637fd555f2e:7ceb3c18f8897cee18d9b54ca3df87568565a8f28352f8609fe1757353c370e3', '9876543210', 'PhD Mathematics', 'Mathematics, Physics', 10, 800.00, 'Experienced university lecturer who makes calculus and mechanics easy to understand.', 'Mon/Wed/Fri evenings, Saturday mornings'),
('Rahul Verma',      'rahul.verma@tutor.com',  '65536:e86f0fe9f09396cba512a637fd555f2e:7ceb3c18f8897cee18d9b54ca3df87568565a8f28352f8609fe1757353c370e3', '9876543211', 'M.Tech Computer Science', 'Computer Science, Java Programming', 6, 700.00, 'Software engineer turned tutor. Specialises in Java, DSA and DBMS.', 'Tue/Thu evenings, Saturday daytime'),
('Priya Nair',       'priya.nair@tutor.com',   '65536:e86f0fe9f09396cba512a637fd555f2e:7ceb3c18f8897cee18d9b54ca3df87568565a8f28352f8609fe1757353c370e3', '9876543212', 'MA English Literature', 'English, Literature', 4, 450.00, 'Helps students improve grammar, writing and spoken English.', 'Weekdays 3 PM - 7 PM'),
('Suresh Patil',     'suresh.patil@tutor.com', '65536:e86f0fe9f09396cba512a637fd555f2e:7ceb3c18f8897cee18d9b54ca3df87568565a8f28352f8609fe1757353c370e3', '9876543213', 'M.Sc Chemistry', 'Chemistry, Biology', 8, 600.00, 'Board and entrance exam preparation expert.', 'Wednesday evenings, Sunday mornings'),
('Meera Kulkarni',   'meera.k@tutor.com',      '65536:e86f0fe9f09396cba512a637fd555f2e:7ceb3c18f8897cee18d9b54ca3df87568565a8f28352f8609fe1757353c370e3', '9876543214', 'M.Com, CA Inter', 'Economics, Accountancy', 5, 550.00, 'Simplifies accounting concepts with real-life examples.', 'Tue/Thu/Sat evenings');

INSERT INTO learners (full_name, email, password, phone, education_level, preferred_subject) VALUES
('Aarav Kumar', 'aarav.kumar@learner.com', '65536:bf1dff5e7a140aed0545efcdb0880633:514629d3a6b555e26301e282ed643eb146209e0a2bafd765d421c4dde4fe1ecb', '9123456780', 'Undergraduate',    'Computer Science'),
('Sneha Desai',  'sneha.desai@learner.com', '65536:bf1dff5e7a140aed0545efcdb0880633:514629d3a6b555e26301e282ed643eb146209e0a2bafd765d421c4dde4fe1ecb', '9123456781', 'Higher Secondary', 'Physics'),
('Rohan Joshi',  'rohan.joshi@learner.com', '65536:bf1dff5e7a140aed0545efcdb0880633:514629d3a6b555e26301e282ed643eb146209e0a2bafd765d421c4dde4fe1ecb', '9123456782', 'Undergraduate',    'Economics'),
('Kavya Reddy',  'kavya.reddy@learner.com', '65536:bf1dff5e7a140aed0545efcdb0880633:514629d3a6b555e26301e282ed643eb146209e0a2bafd765d421c4dde4fe1ecb', '9123456783', 'School',           'Chemistry');

INSERT INTO tutor_availability (tutor_id, day_of_week, start_time, end_time) VALUES
(1,'Monday','16:00','20:00'),(1,'Wednesday','16:00','20:00'),(1,'Friday','16:00','20:00'),(1,'Saturday','09:00','13:00'),
(2,'Tuesday','17:00','21:00'),(2,'Thursday','17:00','21:00'),(2,'Saturday','10:00','16:00'),
(3,'Monday','15:00','19:00'),(3,'Tuesday','15:00','19:00'),(3,'Wednesday','15:00','19:00'),(3,'Thursday','15:00','19:00'),(3,'Friday','15:00','19:00'),
(4,'Wednesday','16:00','20:00'),(4,'Sunday','10:00','14:00'),
(5,'Tuesday','17:00','20:00'),(5,'Thursday','17:00','20:00'),(5,'Saturday','17:00','20:00');

-- Dates are relative to the day you import the script (sample data is inserted directly, so it ignores availability).
INSERT INTO sessions (tutor_id, learner_id, subject, session_date, start_time, end_time, duration, total_amount, session_status, remarks) VALUES
(1,1,'Mathematics',     DATE_SUB(CURDATE(), INTERVAL 7 DAY),  '16:00','17:00', 60,  800.00,'Completed','Covered integration basics'),
(2,2,'Java Programming',DATE_SUB(CURDATE(), INTERVAL 5 DAY),  '17:00','18:30', 90, 1050.00,'Completed','OOP concepts'),
(3,3,'English',         DATE_SUB(CURDATE(), INTERVAL 3 DAY),  '15:00','16:00', 60,  450.00,'Completed','Essay writing'),
(1,2,'Physics',         DATE_ADD(CURDATE(), INTERVAL 2 DAY),  '16:00','18:00',120, 1600.00,'Approved','Laws of motion'),
(2,1,'Computer Science',DATE_ADD(CURDATE(), INTERVAL 3 DAY),  '18:00','19:00', 60,  700.00,'Approved','DBMS normalisation'),
(4,4,'Chemistry',       DATE_ADD(CURDATE(), INTERVAL 4 DAY),  '16:00','17:30', 90,  900.00,'Pending','Organic chemistry doubts'),
(5,3,'Economics',       DATE_ADD(CURDATE(), INTERVAL 5 DAY),  '17:00','18:00', 60,  550.00,'Pending','Demand and supply'),
(3,4,'Literature',      DATE_SUB(CURDATE(), INTERVAL 10 DAY), '15:00','16:30', 90,  675.00,'Cancelled','Learner unavailable'),
(4,1,'Biology',         DATE_SUB(CURDATE(), INTERVAL 2 DAY),  '16:00','17:00', 60,  600.00,'Rejected','Tutor on leave'),
(1,3,'Mathematics',     DATE_ADD(CURDATE(), INTERVAL 6 DAY),  '09:00','10:30', 90, 1200.00,'Pending','Trigonometry revision');

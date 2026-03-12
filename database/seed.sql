-- IssueFlow Demo Seed Data
-- Run AFTER schema.sql
-- Passwords are SHA-256 hashed

USE issueflow_db;

SET FOREIGN_KEY_CHECKS = 0;
DELETE FROM activity_logs;
DELETE FROM comments;
DELETE FROM bugs;
DELETE FROM project_users;
DELETE FROM projects;
DELETE FROM users;
SET FOREIGN_KEY_CHECKS = 1;

-- ── USERS ─────────────────────────────────────────────────
-- Passwords: admin123, tester123, dev123, sara123, ryan123
INSERT INTO users (user_id, name, email, password, role) VALUES
(1, 'Alice Johnson', 'admin@issueflow.dev',  '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 'Admin'),
(2, 'Marcus Lee',    'tester@issueflow.dev', '854ddc006369eb7bac38bb6690e7f9b05d0d68659be1f96564df407d653e0df2', 'Tester'),
(3, 'David Chen',    'dev@issueflow.dev',    '87274af01876341455b32d805946f272871bb42effa6604dccf28bb027afa82b', 'Developer'),
(4, 'Sara Patel',    'sara@issueflow.dev',   '0b14d501a594442a01c6859541bcb3e8164d183d32937b851835442f69d5c94e', 'Developer'),
(5, 'Ryan Torres',   'ryan@issueflow.dev',   '4e07408562bedb8b60ce05c1decbcbb2a8e46468e3c4cb2807fcdf0640f3f7ad', 'Tester');

-- ── PROJECTS ──────────────────────────────────────────────
INSERT INTO projects (project_id, project_name, description, created_by, status, created_date) VALUES
(1, 'Project Alpha',  'Core authentication and user management system rebuild.', 1, 'Active',   '2024-01-15'),
(2, 'Project Beta',   'Payments integration and billing module.',                1, 'Active',   '2024-01-20'),
(3, 'IssueFlow',      'Internal bug tracking platform development.',             1, 'Active',   '2024-02-01'),
(4, 'Mobile App API', 'Mobile app backend REST API services.',                   1, 'Active',   '2024-02-10'),
(5, 'Project Delta',  'Data analytics dashboard and reporting module.',          1, 'Archived', '2024-01-05');

-- ── PROJECT USERS ─────────────────────────────────────────
INSERT INTO project_users (project_id, user_id) VALUES
(1,2),(1,3),(1,4),
(2,2),(2,4),(2,5),
(3,2),(3,3),(3,5),
(4,3),(4,4),(4,5),
(5,2),(5,3);

-- ── BUGS ──────────────────────────────────────────────────
SET FOREIGN_KEY_CHECKS = 0;
INSERT INTO bugs (bug_id, bug_code, title, description, severity, priority, status, project_id, assigned_to, reported_by, created_date, updated_date) VALUES
(101,'IF-101','API failing on user creation','Steps to Reproduce:\n1. POST /api/users with valid JSON\n\nExpected: User created\nActual: 500 error','Critical','P1','In Progress',1,3,2,'2024-03-01','2024-03-04'),
(102,'IF-102','Login page not responsive on mobile','Steps to Reproduce:\n1. Open on 375px width\n\nExpected: Responsive layout\nActual: Input fields overflow','Medium','P2','Open',1,NULL,2,'2024-03-02','2024-03-02'),
(103,'IF-103','Password reset email not sent','Steps to Reproduce:\n1. Click Forgot Password\n2. Submit email\n\nExpected: Email received\nActual: Nothing sent','High','P1','Resolved',1,3,5,'2024-02-28','2024-03-06'),
(104,'IF-104','Session token not invalidated on logout','Steps to Reproduce:\n1. Copy session token\n2. Logout\n3. Use token\n\nExpected: 401\nActual: Still works','Critical','P1','Open',1,NULL,2,'2024-03-07','2024-03-07'),
(105,'IF-105','User role dropdown shows incorrect options','Steps to Reproduce:\n1. Edit User\n2. Open dropdown\n\nExpected: 3 roles\nActual: Duplicate Tester','Low','P3','Closed',1,4,5,'2024-02-25','2024-03-03'),
(106,'IF-106','Payment gateway timeout on checkout','Steps to Reproduce:\n1. Checkout\n2. Pay Now\n\nExpected: Under 3s\nActual: 30s timeout','Critical','P1','In Progress',2,4,2,'2024-03-03','2024-03-05'),
(107,'IF-107','Invoice PDF missing line items','Steps to Reproduce:\n1. Purchase\n2. Download PDF\n\nExpected: Line items\nActual: Total only','High','P2','Open',2,NULL,5,'2024-03-04','2024-03-04'),
(108,'IF-108','Duplicate charge on payment retry','Steps to Reproduce:\n1. Checkout timeout\n2. Retry\n\nExpected: 1 charge\nActual: 2 charges','Critical','P1','Resolved',2,4,2,'2024-03-01','2024-03-08'),
(109,'IF-109','Coupon code accepts expired coupons','Steps to Reproduce:\n1. Apply SAVE20\n\nExpected: Error\nActual: Discount applied','High','P2','Open',2,NULL,5,'2024-03-06','2024-03-06'),
(110,'IF-110','Bug list pagination breaks on filter','Steps to Reproduce:\n1. Filter Open\n2. Page 2\n\nExpected: Filtered page 2\nActual: Filter resets','Medium','P2','Open',3,NULL,2,'2024-03-05','2024-03-05'),
(111,'IF-111','Dashboard charts not loading on Safari','Steps to Reproduce:\n1. Safari 16\n2. Open Dashboard\n\nExpected: Charts\nActual: Blank','High','P2','Closed',3,3,5,'2024-02-20','2024-03-01'),
(112,'IF-112','User role change not reflected immediately','Steps to Reproduce:\n1. Change role\n2. Refresh\n\nExpected: New role\nActual: Old role','Low','P3','Open',3,NULL,2,'2024-03-06','2024-03-06'),
(113,'IF-113','Search returns no results for partial match','Steps to Reproduce:\n1. Search login\n\nExpected: Matches\nActual: Empty','Medium','P3','Resolved',3,4,5,'2024-03-02','2024-03-07'),
(114,'IF-114','App crashes on login with special characters','Steps to Reproduce:\n1. Password p@ss!w0rd#\n2. Login\n\nExpected: Login\nActual: NPE crash','Critical','P1','Open',4,NULL,2,'2024-03-07','2024-03-07'),
(115,'IF-115','GET /api/products returns 404 on valid ID','Steps to Reproduce:\n1. GET /api/products/42\n\nExpected: 200\nActual: 404','High','P1','In Progress',4,3,5,'2024-03-05','2024-03-07'),
(116,'IF-116','Push notifications not delivered on Android 14','Steps to Reproduce:\n1. Android 14\n2. Trigger push\n\nExpected: Notification\nActual: Nothing','High','P2','Open',4,NULL,2,'2024-03-06','2024-03-06'),
(117,'IF-117','Image upload silently fails above 2MB','Steps to Reproduce:\n1. Upload >2MB image\n\nExpected: Error\nActual: Silent fail','Medium','P2','Resolved',4,4,5,'2024-03-03','2024-03-08');
SET FOREIGN_KEY_CHECKS = 1;

-- ── COMMENTS ──────────────────────────────────────────────
INSERT INTO comments (bug_id, user_id, comment_text, created_at) VALUES
(101,3,'Reproduced locally. Root cause is in UserDAO.addUser() — null pointer when email already exists.','2024-03-04 09:15:00'),
(101,2,'Thanks David. Also confirmed on staging. Ping me when ready for verification.','2024-03-04 11:30:00'),
(101,3,'Fix pushed to branch fix/user-creation-npe. Ready for testing by EOD.','2024-03-04 16:45:00'),
(103,3,'Found the issue — app.properties had wrong SMTP sender password after config change.','2024-03-06 10:00:00'),
(103,5,'Verified. Password reset email received within 30 seconds on 3 test accounts.','2024-03-06 15:30:00'),
(105,4,'Fixed the dropdown — was a copy-paste error in the HTML select element.','2024-03-02 14:00:00'),
(105,5,'Verified on Chrome and Firefox. Correct roles showing. Closing.','2024-03-03 10:00:00'),
(106,4,'Investigating Stripe webhook timeouts. Suspect thread pool too small for concurrent orders.','2024-03-05 14:00:00'),
(106,2,'This is blocking our release. Can we get a hotfix asap?','2024-03-05 15:20:00'),
(106,1,'Escalating to P1. Sara please prioritise this.','2024-03-05 16:00:00'),
(108,4,'Root cause: retry logic was not checking if initial charge succeeded. Fixed.','2024-03-07 11:00:00'),
(108,2,'Tested 5 retry scenarios on staging. No duplicate charges. Marking Resolved.','2024-03-08 09:30:00'),
(111,3,'Fixed by loading Chart.js CDN before inline chart code in dashboard.html.','2024-02-28 16:00:00'),
(111,5,'Confirmed working on Safari 16.3 and Safari 17. Closing.','2024-03-01 09:45:00'),
(113,4,'Search was doing exact match. Updated to SQL LIKE keyword query. Fixed.','2024-03-07 14:00:00'),
(113,5,'Verified — partial search works correctly now.','2024-03-07 17:00:00'),
(114,2,'Reproduced on Android and iOS. NPE at line 47 of AuthController.java.','2024-03-07 13:00:00'),
(115,3,'Route mapping had a typo /produts instead of /products. Fixing now.','2024-03-07 10:00:00'),
(117,4,'Fixed — added server-side file size validation with proper error response.','2024-03-08 11:00:00'),
(117,5,'Tested 1MB, 2MB, 3MB, 5MB files. Files over 2MB now show correct error.','2024-03-08 14:00:00');

-- ── ACTIVITY LOGS ─────────────────────────────────────────
INSERT INTO activity_logs (bug_id, user_id, action, created_at) VALUES
(101,2,'Bug created','2024-03-01 10:00:00'),
(101,1,'Bug assigned to David Chen','2024-03-02 09:00:00'),
(101,1,'Priority changed to P1','2024-03-02 09:05:00'),
(101,3,'Status changed to In Progress','2024-03-04 09:00:00'),
(103,5,'Bug created','2024-02-28 11:00:00'),
(103,1,'Bug assigned to David Chen','2024-03-01 08:30:00'),
(103,3,'Status changed to Resolved','2024-03-06 10:00:00'),
(105,5,'Bug created','2024-02-25 14:00:00'),
(105,4,'Status changed to Resolved','2024-03-02 14:00:00'),
(105,5,'Status changed to Closed','2024-03-03 10:00:00'),
(106,2,'Bug created','2024-03-03 10:00:00'),
(106,1,'Bug assigned to Sara Patel','2024-03-03 11:00:00'),
(106,1,'Priority changed to P1','2024-03-05 16:00:00'),
(106,4,'Status changed to In Progress','2024-03-05 14:00:00'),
(108,2,'Bug created','2024-03-01 09:00:00'),
(108,4,'Status changed to Resolved','2024-03-07 11:00:00'),
(111,5,'Bug created','2024-02-20 11:00:00'),
(111,3,'Status changed to Resolved','2024-02-28 16:00:00'),
(111,5,'Status changed to Closed','2024-03-01 09:45:00'),
(113,4,'Status changed to Resolved','2024-03-07 14:00:00'),
(114,2,'Bug created','2024-03-07 09:00:00'),
(114,1,'Severity escalated to Critical','2024-03-07 10:00:00'),
(115,3,'Status changed to In Progress','2024-03-07 10:00:00'),
(117,4,'Status changed to Resolved','2024-03-08 11:00:00');

-- ── VERIFY ────────────────────────────────────────────────
SELECT 'USERS'         AS table_name, COUNT(*) AS total FROM users
UNION ALL SELECT 'PROJECTS',    COUNT(*) FROM projects
UNION ALL SELECT 'BUGS',        COUNT(*) FROM bugs
UNION ALL SELECT 'COMMENTS',    COUNT(*) FROM comments
UNION ALL SELECT 'ACTIVITY LOGS', COUNT(*) FROM activity_logs;

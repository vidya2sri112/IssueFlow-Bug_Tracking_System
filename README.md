# 🐛 IssueFlow — Bug Tracking System

A full-stack bug tracking and collaboration web application built with **Java Servlets**, **MySQL**, **Apache Tomcat**, and vanilla **HTML/CSS/JavaScript**.

---

## ✨ Features

- 🔐 **Role-based authentication** — Admin, Developer, Tester
- 🐛 **Bug management** — Create, view, update, filter bugs
- 📊 **Dashboard** — Live stats, bugs per project, severity charts
- 👥 **User management** — Admin can add/edit/delete users
- 📁 **Project management** — Track bugs per project
- 💬 **Comments** — Discuss bugs with your team
- 🔁 **Workflow** — Status transitions enforced by role
- 📱 **Responsive UI** — Works on desktop and mobile

---

## 🏗️ Tech Stack

| Layer     | Technology                        |
|-----------|-----------------------------------|
| Backend   | Java 17, Servlet API 4.0          |
| Database  | MySQL 8.0                         |
| Server    | Apache Tomcat 9.x                 |
| Frontend  | HTML5, CSS3, Vanilla JavaScript   |
| Build     | Maven 3.8+                        |
| JSON      | Google Gson 2.10                  |

---

## 📋 Prerequisites

- ☕ **Java JDK 17+** — [Download](https://adoptium.net/)
- 🐱 **Apache Tomcat 9.x** — [Download](https://tomcat.apache.org/download-90.cgi)
- 🐬 **MySQL 8.0+** — [Download](https://dev.mysql.com/downloads/)
- 🔧 **Maven 3.8+** — [Download](https://maven.apache.org/download.cgi)
- 💻 **IDE** — IntelliJ IDEA or Eclipse (recommended)

---

## 🚀 Installation & Setup

### 1. Clone the Repository

```bash
git clone https://github.com/YOUR_USERNAME/issueflow.git
cd issueflow
```

### 2. Set Up the Database

Open **MySQL Workbench** and run:

```sql
CREATE DATABASE issueflow_db;
USE issueflow_db;
```

Then run the schema and seed files from the `database/` folder:

```bash
mysql -u root -p issueflow_db < database/schema.sql
mysql -u root -p issueflow_db < database/seed.sql
```

### 3. Configure Database Connection

Edit `src/main/java/com/issueflow/util/DBConnection.java`:

```java
private static final String DB_URL  = "jdbc:mysql://localhost:3306/issueflow_db";
private static final String DB_USER = "root";
private static final String DB_PASS = "YOUR_MYSQL_PASSWORD";
```

### 4. Build the Project

```bash
mvn clean package
```

This generates `target/issueflow.war`.

### 5. Deploy to Tomcat

```bash
# Windows
copy target\issueflow.war C:\apache-tomcat-9.x\webapps\

# macOS / Linux
cp target/issueflow.war /opt/tomcat/webapps/
```

### 6. Start Tomcat & Open the App

```bash
# Windows
C:\apache-tomcat-9.x\bin\startup.bat

# macOS / Linux
/opt/tomcat/bin/startup.sh
```

Open: **http://localhost:8080/issueflow**
> If using port 8085: http://localhost:8085/issueflow

---

## 🔑 Demo Login Credentials

| Role      | Email                        | Password   |
|-----------|------------------------------|------------|
| Admin     | admin@issueflow.dev          | admin123   |
| Developer | dev@issueflow.dev            | dev123     |
| Developer | sara@issueflow.dev           | sara123    |
| Tester    | tester@issueflow.dev         | tester123  |
| Tester    | ryan@issueflow.dev           | ryan123    |

---

## 📁 Project Structure

```
issueflow/
├── src/
│   └── main/
│       ├── java/com/issueflow/
│       │   ├── dao/              # Database access (JDBC)
│       │   ├── model/            # Entity classes
│       │   ├── service/          # Business logic
│       │   ├── servlet/          # HTTP API endpoints
│       │   └── util/             # DB connection, utilities
│       └── webapp/
│           ├── pages/            # HTML pages
│           ├── js/               # data.js, nav.js
│           ├── css/              # style.css
│           ├── WEB-INF/web.xml
│           └── index.html        # Login page
├── database/
│   ├── schema.sql                # Table definitions
│   └── seed.sql                  # Demo data
├── frontend/                     # Standalone frontend (no server)
├── pom.xml
├── .gitignore
└── README.md
```

---

## 🔄 Role Permissions

| Action                  | Admin | Developer | Tester |
|-------------------------|:-----:|:---------:|:------:|
| View all bugs           | ✅    | ✅        | ✅     |
| Report a bug            | ✅    | ❌        | ✅     |
| Start work (In Progress)| ✅    | ✅        | ❌     |
| Mark Resolved           | ✅    | ✅        | ❌     |
| Verify & Close          | ✅    | ❌        | ✅     |
| Manage users            | ✅    | ❌        | ❌     |
| Manage projects         | ✅    | ❌        | ❌     |

---

## 🗄️ Database Schema

```
users         — user_id, name, email, password (SHA-256), role
projects      — project_id, project_name, description, created_by, status, created_date
bugs          — bug_id, bug_code, title, description, severity, priority, status,
                project_id, assigned_to, reported_by, created_date, updated_date
comments      — comment_id, bug_id, user_id, comment_text, created_at
project_users — project_id, user_id
activity_logs — log_id, bug_id, user_id, action, created_at
```

---

## 🌐 API Endpoints

| Method | Endpoint                | Description            |
|--------|-------------------------|------------------------|
| POST   | `/api/auth/login`       | Login                  |
| POST   | `/api/auth/logout`      | Logout                 |
| GET    | `/api/bugs`             | Get all bugs           |
| POST   | `/api/bugs`             | Create bug             |
| GET    | `/api/bugs/{id}`        | Get bug by ID          |
| PUT    | `/api/bugs/{id}`        | Update bug             |
| GET    | `/api/projects`         | Get all projects       |
| POST   | `/api/projects`         | Create project         |
| GET    | `/api/users`            | Get all users          |
| POST   | `/api/users`            | Create user            |
| DELETE | `/api/users/{id}`       | Delete user            |
| GET    | `/api/comments/{bugId}` | Get comments for bug   |
| POST   | `/api/comments`         | Add comment            |

---

## 🛠️ Troubleshooting

**Bugs not showing on dashboard?**
- Open browser Console (F12) and check for errors
- Confirm MySQL has data: `SELECT COUNT(*) FROM bugs;`
- Check `DBConnection.java` has the correct password

**Login not working?**
- Passwords are SHA-256 hashed in the database
- Use the demo credentials listed above

**Build failing?**
- Confirm Java 17 and Maven are in PATH: `java -version` and `mvn -version`

**Port conflict?**
- Edit `conf/server.xml` in Tomcat to change the port number

---

## 👤 Author

Built as an academic/portfolio project demonstrating full-stack Java web development with MVC architecture.

---

## 📄 License

This project is for educational purposes.

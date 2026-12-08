# PeopleDesk HRMS

HR management system with three separate dashboards (Owner, HR, Employee).

- **Backend:** Spring Boot 3, Spring Security (JWT), Spring Data JPA, MySQL
- **Frontend:** React 18, Vite, React Router, Axios, Recharts

## 1. What you need installed

| Tool | Version |
|---|---|
| Java (JDK) | 17 or newer |
| Maven | 3.9 or newer |
| Node.js | 18 or newer |
| MySQL | 8.x, running on port 3306 |

## 2. Run the backend

1. Open `backend/src/main/resources/application.properties` and set your MySQL username and password:
   ```
   spring.datasource.username=root
   spring.datasource.password=root
   ```
   The database `hrms_db` and all tables are created automatically on first start.
2. Start it:
   ```
   cd backend
   mvn spring-boot:run
   ```
3. The API runs at `http://localhost:8080`. On the first start the app fills the empty database with demo employees, payroll, leaves, holidays and performance records.

## 3. Run the frontend

```
cd frontend
npm install
npm run dev
```

Open `http://localhost:5173`. The API address is set in `frontend/.env` (`VITE_API_URL`).

## 4. Demo accounts

| Role | Login ID (email) | Password |
|---|---|---|
| Owner | owner@company.com | Owner@123 |
| HR | hr@company.com | Hr@123 |
| Employee | arjun@company.com | Emp@123 |

Other seeded employees (sneha, imran, divya, karthik, ananya, all `@company.com`) use the password `Emp@123`. These are sample credentials for local use only.

## 5. Who can do what

| Action | Owner | HR | Employee |
|---|---|---|---|
| Dashboard and charts | Company-wide, with payroll | Company-wide, no payroll | Own data |
| Add employees (sets login email and password) | Yes | Yes | No |
| Edit employees, reset their password | Yes | Yes (not the owner account) | No |
| Delete employees | Yes | No | No |
| Change roles and salary | Yes | No | No |
| View, edit, delete payroll | Yes | No | Own payslips only |
| Approve or reject leave | Yes | Yes | No |
| Delete leave requests | Yes | No | Cancel own pending request |
| Apply for leave | Yes | Yes | Yes |
| Add and edit holidays | Yes | Yes | View only |
| Delete holidays | Yes | No | No |
| Edit own name and phone, change own password | Yes | Yes | Yes |

Rules are enforced on the server with `@PreAuthorize` in the controllers. The React app also hides what a role cannot use, but the server is what actually protects the data.

## 6. Project structure

```
backend/src/main/java/com/peopledesk/hrms/
  controller/   REST endpoints (Auth, Employee, Leave, Holiday, Payroll, Dashboard)
  service/      Business rules (leave balance, payroll generation, dashboard numbers)
  repository/   Spring Data JPA interfaces
  entity/       Database tables (Employee, LeaveRequest, Payroll, Holiday, ...)
  dto/          Request and response objects
  security/     JWT, filter, user lookup, security configuration
  exception/    One place that turns errors into JSON messages
  config/       DataInitializer (demo data)

frontend/src/
  pages/        Login, Dashboard (Owner / HR / Employee), Employees, Leaves, Holidays, Payroll, Payslips, Profile
  components/   Sidebar, Navbar, Layout, forms, charts, modal, status pill
  services/     One file per API area (axios calls)
  context/      AuthContext (who is signed in)
  hooks/        useFetch
  utils/        Formatting helpers and constants
```

## 7. Main API endpoints

All endpoints except login need the header `Authorization: Bearer <token>`.

| Method | Path | Who |
|---|---|---|
| POST | `/api/auth/login` | Anyone |
| GET | `/api/dashboard/admin` | Owner, HR |
| GET | `/api/dashboard/employee` | Everyone signed in |
| GET, POST | `/api/employees` | Owner, HR |
| PUT | `/api/employees/{id}` | Owner, HR |
| DELETE | `/api/employees/{id}` | Owner |
| GET, PUT | `/api/employees/me` | Everyone (name and phone) |
| PUT | `/api/employees/me/password` | Everyone |
| GET | `/api/leaves` | Owner, HR |
| GET, POST | `/api/leaves/my`, `/api/leaves` | Everyone (own leaves, apply) |
| PUT | `/api/leaves/{id}/status` | Owner, HR |
| PUT | `/api/leaves/{id}/cancel` | Request owner |
| DELETE | `/api/leaves/{id}` | Owner |
| GET | `/api/holidays` | Everyone |
| POST, PUT | `/api/holidays` | Owner, HR |
| DELETE | `/api/holidays/{id}` | Owner |
| GET | `/api/payroll?month=2026-11` | Owner |
| GET | `/api/payroll/my` | Everyone (own payslips) |
| POST, PUT, PATCH, DELETE | `/api/payroll/...` | Owner |

## 8. Demo walkthrough (5 minutes)

1. Sign in as **Owner**. Show the dashboard with payroll charts, then open **Payroll**, generate this month's payroll, edit one record and mark it paid.
2. Open **Employees**, click **Add employee**, enter a name, email, password and role. Sign out.
3. Sign in as the **new employee** with that email and password. Apply for leave, open **Profile**, edit the name and change the password.
4. Sign in as **HR**. Open **Leave requests** and approve the new request. Notice there is no Payroll menu.
5. Sign back in as the employee. The leave shows as approved, the balance dropped, and the history timeline has the new entries.

## 9. Troubleshooting

- **"Cannot reach the server"** in the browser: the backend is not running, or it is not on port 8080.
- **Backend fails with "Access denied for user"**: fix the MySQL username and password in `application.properties`.
- **CORS error**: the frontend must run on `http://localhost:5173`. To use another address, change `app.cors.allowed-origins`.
- **Start again with fresh demo data**: run `DROP DATABASE hrms_db;` in MySQL and start the backend again.
- **Before real use**: change `app.jwt.secret`, remove the demo accounts, and move database credentials out of the properties file.

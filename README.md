# Employee Management System

A full-stack mini project built with Spring Boot REST API, Spring Data JPA, MySQL, HTML5, Bootstrap 5 and Vanilla JavaScript.

## Requirements

- JDK 17 or later
- Eclipse IDE for Enterprise Java and Web Developers (or Eclipse with Spring Tools)
- MySQL Server 8.x and MySQL Workbench (optional GUI)
- Internet connection on first Maven build (to download dependencies)

## Import into Eclipse

1. Extract `EmployeeManagementSystem.zip`.
2. Open Eclipse.
3. Select **File > Import > Maven > Existing Maven Projects**.
4. Browse to the extracted `EmployeeManagementSystem` folder.
5. Select the project and click **Finish**.
6. Wait for Maven dependencies to download.
7. Confirm the project uses JDK 17: right-click project > Properties > Java Build Path.

## Configure MySQL

1. Start MySQL Server.
2. Open MySQL Workbench and connect to your local server.
3. Open and execute `database/employeedb.sql` if you want the sample records.
4. Open `src/main/resources/application.properties`.
5. The default connection is:
   - URL: `jdbc:mysql://localhost:3306/employeedb`
   - Username: `root`
   - Password: `root`
6. Change `spring.datasource.password` to your actual MySQL root password.

The application can create the database automatically because the JDBC URL includes `createDatabaseIfNotExist=true`. The SQL file creates the table and inserts sample records. Hibernate also creates/updates the table on startup.

If you execute the SQL file more than once, it will insert the sample rows again. Execute it only once in a fresh database.

## Run the application

1. In Eclipse, open `EmployeeManagementApplication.java`.
2. Right-click > **Run As > Java Application** (or Spring Boot App if Spring Tools is installed).
3. Wait until the console shows that Tomcat started on port 8080.
4. Open **http://localhost:8080** in your browser.

Do not open `index.html` directly from File Explorer. It must be served by Spring Boot so the frontend can call `/api/v1/employees`.

## REST API endpoints

| Method | URL | Purpose |
|---|---|---|
| POST | `/api/v1/employees` | Create employee |
| GET | `/api/v1/employees` | List all employees |
| GET | `/api/v1/employees/{empNo}` | Get one employee |
| PUT | `/api/v1/employees/{empNo}` | Update employee |
| DELETE | `/api/v1/employees/{empNo}` | Delete employee |
| GET | `/api/v1/employees/reports/prefix?letter=A` | Name prefix report |
| GET | `/api/v1/employees/reports/experience?years=3` | Minimum experience report |
| GET | `/api/v1/employees/reports/salary?minSalary=30000` | Minimum salary report |

### Example POST body

```json
{
  "empName": "Meera Rao",
  "doj": "2022-05-15",
  "gender": "Female",
  "bsalary": 45000.00
}
```

## Validation rules

- Employee name is mandatory and limited to 100 characters.
- Date of joining is mandatory and cannot be in the future.
- Gender must be Male, Female or Other.
- Basic salary must be greater than zero and supports up to 2 decimal places.
- Missing employee IDs return HTTP 404.
- Invalid inputs return HTTP 400 with a JSON error message.
- Successful creation returns HTTP 201; reads and updates return HTTP 200; deletion returns HTTP 204.

## Project layers

- `entity`: Employee JPA entity mapped to MySQL table `Employee`.
- `dto`: request/response data transfer object.
- `repository`: Spring Data JPA repository and derived query methods.
- `service`: service interface and business logic implementation.
- `controller`: REST endpoints.
- `exception`: centralized JSON error responses.
- `static`: Bootstrap frontend, CSS and JavaScript fetch integration.

## Important note about IDs

The SQL primary key is `INT`, so the Java entity ID and repository generic ID type are `Integer` for consistent mapping.

## Troubleshooting

- **Access denied for user root:** Correct the password in `application.properties`.
- **Communications link failure:** Start MySQL Server and check port 3306.
- **Port 8080 already in use:** Stop the other application or change `server.port`.
- **Java version error:** Set Eclipse project JRE to JDK 17 or later.
- **Maven dependencies not downloading:** Check internet access, then right-click project > Maven > Update Project.
- **Page not found:** Run the Spring Boot application and visit `http://localhost:8080`, not the file directly.

## Screenshots for lab record

After running the application, capture:
1. Dashboard with employee list.
2. Add employee form and successful save.
3. Employee update.
4. Delete confirmation and updated list.
5. Prefix report.
6. Experience report.
7. Salary report.
8. MySQL Employee table.
9. Postman or browser API response.


## Application Output Screenshots

The following screenshots demonstrate the working of the PeopleDesk Employee Management System.

### 1. Dashboard
![Dashboard](screenshots/Dashboard.png)

### 2. Admin Login
![Admin Login](screenshots/loginpage.png)

### 3. Admin Registration
![Admin Registration](screenshots/registerpage.png)

 
### 7. Reports
![Reports](screenshots/reportpage.png)

 

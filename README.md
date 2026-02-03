# Online Course Registration System

## Prerequisites
1. **Java Development Kit (JDK)**: Ensure Java 8 or higher is installed.
2. **MySQL Database**: You need a running MySQL server.
3. **MySQL Connector/J**: 
   - Please copy your `mysql-connector-j-x.x.x.jar` file into the `lib/` folder of this project.

## Setup
1. **Database Initialization**:
   - Run the SQL scripts in `schema.sql`.
   - Update `src/com/courseregistration/util/DBConnection.java` with your MySQL username and password.

2. **Compilation**:
   ```bash
   javac -d bin -sourcepath src src/com/courseregistration/Main.java src/com/courseregistration/WebServer.java
   ```

3. **Running**:
   **Option A: Console Application**
   ```bash
   java -cp "bin;lib/*" com.courseregistration.Main
   ```
   
   **Option B: Web Browser Application**
   ```bash
   java -cp "bin;lib/*" com.courseregistration.WebServer
   ```
   - Then open [http://localhost:8080](http://localhost:8080).

SMART QUIZ SYSTEM - SHAREABLE PACKAGE

What this package contains:
- SmartQuizSystem.jar
- app.properties
- lib\mysql-connector-j-9.6.0.jar
- database\smartquiz_export.sql
- setup-database.bat
- run-smartquiz.bat

What the other person needs:
1. Java JDK or JRE installed
2. MySQL Server installed
3. MySQL command-line client available

How to use:
1. Open setup-database.bat
2. Enter MySQL username when asked
3. Import the included database dump into a local database named smartquiz
4. If needed, open app.properties and change the MySQL host, database, username, or password
5. Run run-smartquiz.bat

Important:
- The app reads database settings from app.properties
- The default values are:
  - database: smartquiz
  - host: localhost
  - user: root
  - password: empty by default
- The other person can edit app.properties directly without rebuilding the app

Default login data:
- Any users already inside the exported smartquiz database will be available after import.

Quick start:
1. Install Java
2. Install MySQL
3. Run setup-database.bat
4. Edit app.properties if needed
5. Run run-smartquiz.bat

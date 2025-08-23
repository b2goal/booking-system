# Jitsu Booking System

This is a backend system for a booking application, built with Java.

## Prerequisites

Before you begin, ensure you have the following installed:
- [Java Development Kit (JDK) 17](https://www.oracle.com/java/technologies/javase/jdk17-archive-downloads.html)
- [Apache Maven](https://maven.apache.org/download.cgi)
- [Docker](https://www.docker.com/products/docker-desktop/) and [Docker Compose](https://docs.docker.com/compose/install/)

## Getting Started

Follow these steps to get the application up and running on your local machine.

### 1. Clone the Repository

```bash
git clone https://github.com/b2goal/booking-system.git
cd jitsu-booking-system
```

### 2. Start the Database

The project uses Docker to run a MySQL database and phpMyAdmin.

1.  Navigate to the root directory of the project.
2.  Run the following command to start the services in the background:

    ```bash
    docker-compose up -d
    ```

This will:
-   Start a MySQL container named `jitsu_mysql_db`.
-   Create a database `jitsu_booking_db` with user `jitsu_user`. **Note:** The default password is `your_strong_user_password` as specified in `docker-compose.yml` and `src/main/java/com/jitsu/booking/config/DatabaseConfig.java`.
-   Start a phpMyAdmin container accessible at [http://localhost:8081](http://localhost:8081).

### 3. Build the Project

Use Maven to compile the project and download all dependencies.

```bash
mvn clean install
```

### 4. Run the Application

You can run the application directly from your IDE by running the `main` method in the `Application.java` file located at `src/main/java/com/jitsu/booking/Application.java`.

Once started, the server will be running on `http://localhost:8080`.

## Configuration

-   **Database**: The database connection details are configured in `src/main/java/com/jitsu/booking/config/DatabaseConfig.java`. They are set to match the `docker-compose.yml` file.
    -   **URL**: `jdbc:mysql://localhost:3306/jitsu_booking_db`
    -   **Username**: `jitsu_user`
    -   **Password**: `your_strong_user_password`
-   **Server Port**: The application runs on port `8080` by default, as defined in `Application.java`.

## Database Management

You can manage the database using phpMyAdmin.
-   **URL**: [http://localhost:8081](http://localhost:8081)
-   **Server**: `mysql-db`
-   **Username**: `jitsu_user`
-   **Password**: `your_strong_user_password`

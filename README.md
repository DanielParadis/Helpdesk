# Help Desk Application

A role-based helpdesk application written in Java Spring Boot.

## Core Stack and Frameworks
- Java 17
- Maven 4.0.0
- Spring Boot
- Web & MVC
- Spring Boot JPA
- Spring Boot Security
- Spring Boot Validation
- Sqlite DBDC
- Hibernate
- JWT
- Lombok
- HTML/JS & CSS

## Entities
Entities are kept flat, utilizing foreign keys (Long) as opposed to hydrating relationships to prevent circular dependencies.

Entities are located in "src/main/java/com/example/demo/entity"

## Repositories
Repositories are extended from JpaRepository. They are located in "src/main/java/com/example/demo/repository"

## Services
Services provide core application functionality, often working on entities and repositories.

It's important that controllers call on services and don't implement core functionality themselves.

Services are located in "src/main/java/com/example/demo/service"

## Controllers
Controllers expose core functionality through API endpoints. The AuthService is used to protect endpoints by reading a session cookie and verifying its legitimacy.

The AuthService also provides a method to check for specific permissions:
```
UserWithPermissionsDto user;
try {
    user = authService.auth(token);
} catch (Exception e) {
    return ResponseEntity.status(401).body("You are not authorized!");
}
if(!authService.hasPermission(user, "Role:Admin")){
    return ResponseEntity.status(403).body("You don't have permissions to perform this action!");
}
```

Controllers are located in "src/main/java/com/example/demo/controller"

## DTOs and POJOs
There are times when data needs to be moved around services, controllers, front end and back end.
The Data Transfer Object pattern is used for this task. All DTOs are located in "src/main/java/com/example/demo/dto"

## Front End
The front end is written in HTML, JS, and CSS. The location for the front end is "src/main/resources/static"

### JS
While a lot of JS is embedded in-page in script tags, frequently used JS files are located in "src/main/resources/static/js"

#### data.js
Request helpers are located in "src/main/resources/static/js/data.js"
These helpers provide quick calls to grab data such as a list of users.

Requests where changes are being performed such as PUT, POST, DELETE are typically performed in-page within a script tag.

### CSS
The app uses a global CSS file: "src/main/resources/static/style.css"

## Updating and Testing
This application utilizes a CI/CD pipeline.

When a commit is pushed to the working branch, the CI/CD runs the testing suite. If the tests succeed, a docker image is built.

### Testing Suite
The testing suite is located "src/test/java/com/example/demo/DemoApplicationTests.java"

The suite covers all API edge cases. If a new controller is added, ALL api edge cases must be added to the testing suite.

## Deploying
This project was initially pushed to GitLab as a Capstone project. GitLab CI/CD runs a testing suite and then builds a Docker image.

To deploy this project you would pull the docker image and run it in conjunction with an Nginx reverse proxy to support TLS/HTTPS.
Organization Manager Backend Service

This project implements the backend APIs for managing organization/organizer records as part of the backend internship assignment using Spring Boot 3, Java 17, and H2 Database.

Tech Stack

Language: Java 17+

Framework: Spring Boot 3.x

Dependencies: Spring Web, Spring Data JPA, Spring Validation, Lombok

Database: H2 (In-memory, embedded)

Build Tool: Apache Maven

Features Implemented

Layered Architecture: Controller, Service, Repository, Entity, DTOs.

JPA & Auditing: Used JPA annotations for persistence and @EnableJpaAuditing for automatic createdAt and updatedAt timestamps.

Soft Delete: Organizations are soft-deleted using the isDeleted boolean flag.

Custom Exceptions & Global Handling: Implemented BadRequestException, ConflictException, NotFoundException, and a global handler (@ControllerAdvice) for standardized error responses.

Organizer Code Generation: Automatically generates unique organizerCode in the format ORG00001, ORG00002, etc.

Validation: Used JSR-380 (Jakarta Bean Validation) annotations on DTOs.

Search & Pagination: Implemented a searchable API with pagination and sorting capabilities.

How to Run the Project

Prerequisites

Java Development Kit (JDK) 17 or higher

Apache Maven 3.6+

Steps

Clone the Repository (If applicable):

# Assuming this code is saved in a directory



Build the Project:
Open your terminal in the project root directory (org-manager/) and run the Maven clean and package command:

mvn clean package



Run the Application:
Execute the generated JAR file:

java -jar target/org-manager-0.0.1-SNAPSHOT.jar



The application will start on http://localhost:8080.

Database Access

Since H2 is used, you can access the H2 console to view the database schema and data:

URL: http://localhost:8080/h2-console

JDBC URL: jdbc:h2:mem:orgdb

User Name: sa

Password: password

API Endpoints

All APIs are prefixed with /api/organizers.

1. Register New Organizer (POST)

Creates a new organization record.

Endpoint

Method

Status Codes

/api/organizers

POST

201, 400, 409

Request Body (JSON):

{
"name": "Acme Corp",
"email": "acme@example.com",
"phone": "+1 (555) 123-4567",
"businessType": "Software"
}



Conflict Handling (409): Returns a 409 if the email or phone already exists (and is not soft-deleted). Validation Handling (400): Returns a 400 for invalid fields (e.g., blank name, invalid email format).

2. Get Organizer by ID (GET)

Retrieves the full details of a specific organizer.

Endpoint

Method

Status Codes

/api/organizers/{id}

GET

200, 404

Example: GET /api/organizers/1

3. Search Organizers (GET)

Provides searchable, paginated, and sortable access to organizer records. Returns a lightweight DTO (OrganizationSearchItem).

Endpoint

Method

Status Codes

/api/organizers/search

GET

200

Query Parameters:

Parameter

Default

Description

q

""

Search query string (searches name, email, phone, organizerCode).

page

0

Page number (0-indexed).

size

10

Number of items per page.

sortBy

name

Field to sort by (e.g., name, id, organizerCode).

direction

asc

Sort direction (asc or desc).

Example Search: GET /api/organizers/search?q=corp&page=0&size=5&sortBy=organizerCode&direction=desc
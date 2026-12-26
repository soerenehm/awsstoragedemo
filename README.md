# AWS Demo Project for AWS S3 with Spring Boot

A rest controller offers endpoints to upload, get and delete a file for an already existing AWS S3 bucket.

## - Prerequisites

- Java 21
- Maven 3.6.3 or newer
- Existing AWS S3 bucket in your AWS account.
- Change XXX parameter values in [application.yml](src/main/resources/application.yml), or (recommended) put your real values into `src/main/resources/application-secret.yml`. The `secret` profile is active by default, and this file is ignored by git.

## - Build and run

```bash
mvn clean verify       # compile, run all tests, build the executable jar
mvn test -Dtest=StorageServiceTest   # run a single test class
mvn spring-boot:run    # start the application on http://localhost:8080
java -jar target/awsstoragedemo-0.0.1-SNAPSHOT.jar   # or run the built jar
```

Note: `AWSStorageIntegrationTest` uploads, reads and deletes `projects.json` in the configured S3 bucket and therefore needs valid AWS credentials. To build without it:

```bash
mvn clean verify -Dtest='!AWSStorageIntegrationTest' -Dsurefire.failIfNoSpecifiedTests=false
```

## - Following dependencies are used: 

### Application
- Spring Boot 4.2 (Web MVC, Validation)
- AWS SDK for Java 2.x (S3)
- Lombok

### Swagger
- springdoc-openapi 3.x
- OpenAPI docs [http://localhost:8080/v3/api-docs/](http://localhost:8080/v3/api-docs/)
- Swagger UI [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)

## - REST API Details

For correct usage of REST endpoints see [AWSStorageIntegrationTest](src/test/java/de/example/aws/integration/AWSStorageIntegrationTest.java)

### Upload a file

File has to be attached as form-data in body.

- http://localhost:8080/s3/uploadFile

### Get a file

Set header attribute `url` with `aws.s3.endpointUrl/aws.s3.bucket/filename` 

- http://localhost:8080/s3/getFile

### Delete a file

Set header attribute `url` with `aws.s3.endpointUrl/aws.s3.bucket/filename`   

- http://localhost:8080/s3/deleteFile 

           


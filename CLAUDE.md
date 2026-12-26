# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Overview

Spring Boot demo app that exposes a REST API (`/s3/uploadFile`, `/s3/getFile`, `/s3/deleteFile`) for files in an existing AWS S3 bucket, using AWS SDK for Java v2. Swagger/OpenAPI docs are at `http://localhost:8080/v3/api-docs/` (springdoc).

## Commands

Maven (`pom.xml` with `spring-boot-starter-parent` 4.2.x, Java 21):

```bash
mvn clean verify                                   # compile + test + package (executable jar)
mvn test                                           # all tests (JUnit 5)
mvn test -Dtest=StorageServiceTest                 # single class
mvn test -Dtest=StorageServiceTest#shouldUploadFile # single method
mvn spring-boot:run                                # run the app
```

Build notes:
- The Spring Boot parent manages the versions of Lombok, JUnit, Mockito and Hamcrest, so don't pin them in `pom.xml`. The AWS SDK version comes from the imported `software.amazon.awssdk:bom` (`aws.version`). springdoc (`springdoc-openapi-starter-webmvc-ui`) is pinned through `springdoc.version`, and its 3.x line matches Boot 4.
- Tests use `spring-boot-starter-webmvc-test`. It brings `spring-boot-starter-test` (JUnit Jupiter, Mockito incl. `mockito-junit-jupiter`, Hamcrest) and `spring-boot-resttestclient`, so don't declare those separately. HTTP tests use Spring Framework's `RestTestClient` with `@AutoConfigureRestTestClient`. With `RANDOM_PORT` it is bound to the running server, so relative URIs work. `TestRestTemplate` and `@AutoConfigureTestRestTemplate` are deprecated for removal since Boot 4.2, so don't use them.
- `netty-nio-client` is excluded from `s3` on purpose, because the app only uses the synchronous `S3Client` (via `apache5-client`). Remove the exclusion only if you add `S3AsyncClient`.

## Configuration

- `src/main/resources/application.yml` holds `aws.s3.*` placeholders (`XXX`) and activates the `secret` profile.
- Real credentials go in `src/main/resources/application-secret.yml`, which is gitignored. Never commit real values to `application.yml`.
- `aws.s3.enabled` (default `true`) picks the `StorageRepository` bean in `AWSConfiguration`:
  - `true` → `S3Repository` (real S3 calls)
  - `false` → `LocalRepository`, a stub: `getFileFromBucket` always returns `classpath:projects.json`, and upload/delete return `null`.

## Architecture

Layers: `StorageController` → `StorageService` → `StorageRepository` (interface) → `S3Repository` / `LocalRepository`.

- **Controller** catches every exception and maps it to an HTTP status: upload/delete errors return 500 with a message string, and get errors return 404. The `url` request header (for get and delete) is the full `endpointUrl/bucket/filename`.
- **Service** takes the filename from that URL (the text after the last `/`) and passes only the filename to the repository. On upload it writes the `MultipartFile` to a temp file in the **current working directory** under its original name, uploads it, then deletes it.
- **S3Repository** holds the `S3Client`, bucket and endpoint URL in final fields. It uses Lombok `@Builder`, and `AWSConfiguration` creates the bean via `S3Repository.builder()`. The constructor is kept because the unit tests call it directly. Upload returns `endpointUrl + "/" + bucket + "/" + fileName`.
- `S3Client` is built with a static credentials provider from `aws.s3.access_key_id` / `secret_access_key` and `aws.s3.region`.

## Tests

- `StorageServiceTest` and `StorageRepositoryTest` are Mockito unit tests (the S3 client is mocked), so they need no AWS access.
- `AwsStorageSmokeTest` (context load) and `AWSStorageIntegrationTest` (`RANDOM_PORT`, `TestRestTemplate`) start the full Spring context. The integration tests call **real S3** with the configured credentials: they upload, get and delete `projects.json` in the configured bucket, and they need a valid `application-secret.yml`. The README points to the integration test as the reference for how to call the endpoints.
- `src/main/resources/projects.json` is the fixture file used across tests. The get test checks that the response contains `"Online-Versandhandel"`.

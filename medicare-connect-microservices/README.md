# Medicare Connect Microservices

This zip contains a full starter microservice version of Medicare Connect.

## Services
- Eureka Server: `8761`
- API Gateway: `8080`
- Auth Service: `3601`
- Doctor Service: `3602`
- Appointment Service: `3603`
- Medical Record Service: `3604`
- Admin Service: `3605`
- Notification Service: `3606`
- React Frontend: `3000`

## Versions
- Java 17
- Spring Boot 3.3.13
- Spring Cloud 2023.0.6

These Spring versions are compatible according to Spring Cloud's supported-version guidance and the Eureka/Gateway docs. See Spring Cloud supported versions, Spring Cloud Netflix reference, and Spring Cloud Gateway discovery routing docs. citeturn420718search3turn420718search1turn420718search2

## How to run
1. Start `eureka-server`
2. Start `auth-service`
3. Start `doctor-service`
4. Start `notification-service`
5. Start `appointment-service`
6. Start `medical-record-service`
7. Start `admin-service`
8. Start `api-gateway`
9. In `frontend`, run `npm install` and `npm start`

## Default users
- Admin: `admin@medicare.com` / `Password@123`
- Doctor: `doctor@medicare.com` / `Password@123`
- Patient: `patient@medicare.com` / `Password@123`

## Notes
- All services use H2 in-memory databases for quick local setup.
- Gateway validates JWT by calling auth-service and forwards user headers to downstream services.
- If you want MySQL later, replace each service datasource config in `application.yml`.

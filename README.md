# Payment Gateway Java version

A Spring Boot Payment Gateway service that validates payment requests, forwards them to an acquiring bank simulator, and stores processed transactions for retrieval.

For more info, read [README.md](https://github.com/cko-recruitment/)

## Requirements
- JDK 17
- Docker

## Template structure

src/ - A skeleton SpringBoot Application

test/ - Some simple JUnit tests

imposters/ - contains the bank simulator configuration. Don't change this

.editorconfig - don't change this. It ensures a consistent set of rules for submissions when reformatting code

docker-compose.yml - configures the bank simulator


## API Documentation
For documentation openAPI is included, and it can be found under the following url: **http://localhost:8090/swagger-ui/index.html**

## Running the application
Option1: Running both payment gateway and bank simulator as container applications on docker
Start both the Payment Gateway and the Acquiring Bank Simulator from the root
docker compose up --build

This starts:
• payment_gateway on http://localhost:8090
• bank_simulator on http://localhost:8080 (Mountebank admin UI on http://localhost:2525)

To stop and remove the containers
docker compose down

Option2: Running payment gateway as spring boot application and bank simulator in docker
Start bank simulator
docker compose up bank_simulator

Run payment gateway as springboot application
./gradlew bootRun --console=plain

This starts:
• payment_gateway on http://localhost:8090
• bank_simulator on http://localhost:8080 (Mountebank admin UI on http://localhost:2525)

To stop and remove the container
docker compose down

## Running Tests

Run all tests from "com.checkout.payment.gateway" package in src/test/java

Command line option:
./gradlew clean test --console=plain


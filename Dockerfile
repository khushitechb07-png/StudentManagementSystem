# ============================================================================
# Multi-stage Dockerfile for Student Management System (Tomcat 9 + Java 17)
# Compatible with Render, Railway, Koyeb, Fly.io, or local Docker
# ============================================================================

# Stage 1: Build WAR with Maven
FROM maven:3.9-eclipse-temurin-17 AS builder
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn -B -DskipTests clean package

# Stage 2: Run WAR on Apache Tomcat 9
FROM tomcat:9.0-jdk17
RUN rm -rf /usr/local/tomcat/webapps/*
COPY --from=builder /app/target/StudentManagementSystem.war /usr/local/tomcat/webapps/ROOT.war

# Support dynamic PORT environment variable used by Render / Railway
ENV PORT=8080
EXPOSE 8080

CMD ["sh", "-c", "sed -i \"s/port=\\\"8080\\\"/port=\\\"${PORT}\\\"/g\" /usr/local/tomcat/conf/server.xml && catalina.sh run"]

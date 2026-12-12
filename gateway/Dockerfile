FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
# The jar is produced by the Maven stage of the Jenkins pipeline
ARG JAR_FILE=target/*.jar
COPY ${JAR_FILE} app.jar
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
FROM maven:3-eclipse-temurin-25
WORKDIR /app
COPY backend .
RUN mvn -q package -DskipTests
CMD ["sh", "-c", "java -jar target/*.jar --server.port=${PORT:-8080}"]
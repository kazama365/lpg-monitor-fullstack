# Build the C# Blazor WebAssembly frontend as static assets.
FROM mcr.microsoft.com/dotnet/sdk:10.0 AS frontend-build
WORKDIR /src/frontend
COPY frontend/LpgMonitor.Client.csproj ./
RUN dotnet restore
COPY frontend/ ./
RUN dotnet publish -c Release --no-restore -o /out

# Add the frontend files to Spring Boot, then build the Java service.
FROM maven:3.9-eclipse-temurin-21 AS backend-build
WORKDIR /src/backend
COPY backend/pom.xml ./
COPY backend/src/ ./src/
COPY --from=frontend-build /out/wwwroot/ ./src/main/resources/static/
RUN mvn -B -DskipTests package

# Run both the website and its API from one service.
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=backend-build /src/backend/target/lpg-monitor-api-0.1.0.jar /app/app.jar
RUN mkdir -p /app/data
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar", "--spring.profiles.active=prod"]

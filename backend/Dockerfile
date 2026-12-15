# building stage
FROM eclipse-temurin:21-jdk AS build
WORKDIR /app

# copy the dependencies
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
RUN ./mvnw -B dependency:go-offline

# copy source code and build jar
COPY src/ src/
RUN ./mvnw -B package -DskipTests

# running stage
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
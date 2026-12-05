# Estágio 1: Build (compila o projeto e gera o .jar)
FROM eclipse-temurin:25-jdk AS build
WORKDIR /app

# Copia o wrapper do Maven e o pom.xml primeiro (aproveita cache das dependências)
COPY mvnw .
COPY .mvn .mvn
COPY pom.xml .
RUN chmod +x mvnw && ./mvnw dependency:go-offline -B

# Copia o código-fonte e gera o .jar (pula testes aqui pois o CI/mvnw verify já roda)
COPY src src
RUN ./mvnw package -DskipTests -B

# Estágio 2: Runtime (imagem final leve só com o .jar)
FROM eclipse-temurin:25-jre
WORKDIR /app

COPY --from=build /app/target/*.jar app.jar

EXPOSE 8090
ENTRYPOINT ["java", "-jar", "app.jar"]
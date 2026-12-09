# Estágio 1: compila com Maven + JDK. Nada deste estágio vai para a imagem final.
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app

# Copia só o pom primeiro: enquanto ele não mudar, o Docker reaproveita o cache das dependências.
COPY pom.xml .
RUN mvn -B -q dependency:go-offline

COPY src ./src
RUN mvn -B -q package -DskipTests

# Estágio 2: só o JRE e o .jar, imagem menor e sem ferramentas de build.
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

# Usuário sem privilégios: se a aplicação for invadida, o atacante não é root no container.
RUN addgroup -S app && adduser -S app -G app
USER app

COPY --from=build /app/target/*.jar app.jar

EXPOSE 6767
ENTRYPOINT ["java", "-jar", "app.jar"]

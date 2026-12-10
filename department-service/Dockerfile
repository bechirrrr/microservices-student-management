# Image legere : seulement le JRE (pas besoin du JDK pour executer)
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

# Utilisateur non-root (bonne pratique de securite, comme dans le projet DevOps)
RUN addgroup -S spring && adduser -S spring -G spring

# Le .jar est construit avant par Maven : mvnw clean package -DskipTests (a la racine)
COPY target/*.jar app.jar
RUN chown spring:spring app.jar
USER spring

ENTRYPOINT ["java", "-jar", "/app/app.jar"]

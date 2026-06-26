# ----- Etapa 1: construir el JAR -----
FROM eclipse-temurin:21-jdk AS build
WORKDIR /app

# Copiar el wrapper de Maven y la configuración
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
RUN chmod +x mvnw

# Descargar dependencias (se cachea si no cambia el pom)
RUN ./mvnw dependency:go-offline -B

# Copiar el código fuente y construir
COPY src/ src/
RUN ./mvnw clean package -DskipTests

# ----- Etapa 2: imagen final, solo el JAR -----
FROM eclipse-temurin:21-jre
WORKDIR /app

# Copiar el JAR construido desde la etapa anterior
COPY --from=build /app/target/*.jar app.jar

# Render asigna el puerto por la variable PORT
EXPOSE 8080

# Arrancar la aplicación
ENTRYPOINT ["java", "-jar", "app.jar"]
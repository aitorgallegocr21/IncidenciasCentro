# Etapa 1: Compilar el .jar ejecutable con JDK 25
FROM eclipse-temurin:25-jdk AS build
WORKDIR /app

COPY mvnw pom.xml ./
COPY .mvn .mvn
RUN chmod +x mvnw && ./mvnw dependency:go-offline -B

COPY src src
RUN ./mvnw clean package -DskipTests -B

# Etapa 2: Imagen final ligera solo con JRE 25
FROM eclipse-temurin:25-jre
WORKDIR /app

# Usuario sin privilegios para ejecutar la aplicación
RUN useradd -r -u 1001 spring
USER spring

COPY --from=build /app/target/*.jar app.jar

EXPOSE 8080

# Limita el uso de RAM para contenedores de 512 MB y escucha en $PORT si la plataforma lo define
ENTRYPOINT ["sh", "-c", "exec java -XX:MaxRAMPercentage=70.0 -XX:+UseSerialGC -Dserver.port=${PORT:-8080} -jar app.jar"]

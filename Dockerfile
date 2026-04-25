# ==========================================
# ETAPA 1: Construcción (Build)
# Aquí Maven descarga las librerías y compila tu código
# ==========================================
FROM maven:3.9.6-eclipse-temurin-17 AS build
WORKDIR /app

# Copiamos el pom.xml y el código fuente
COPY pom.xml .
COPY src ./src

# Compilamos el proyecto saltando los tests para que sea más rápido
RUN mvn clean package -DskipTests

# ==========================================
# ETAPA 2: Ejecución (Run)
# Aquí creamos un entorno súper ligero solo para correr el proyecto
# ==========================================
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

# Copiamos el archivo .jar generado en la Etapa 1
COPY --from=build /app/target/*.jar app.jar

# Render asigna su propio puerto dinámicamente, pero abrimos el 8080 por estándar
EXPOSE 8080

# Comando para ejecutar tu ERP Médico
ENTRYPOINT ["java", "-jar", "app.jar"]
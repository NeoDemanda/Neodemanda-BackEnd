# ==========================================
# Build stage (compilação com JDK 25)
# ==========================================
FROM eclipse-temurin:25-jdk AS build
WORKDIR /app

# Copia dependências e wrappers do Maven
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
RUN sed -i 's/\r$//' mvnw && chmod +x mvnw && ./mvnw dependency:go-offline -B

# Copia código-fonte e compila gerando o executável JAR
COPY src/ src/
RUN ./mvnw clean package -DskipTests -Dmaven.test.skip=true

# ==========================================
# Run stage (imagem final leve com JRE 25)
# ==========================================
FROM eclipse-temurin:25-jre
WORKDIR /app

# Copia o JAR compilado
COPY --from=build /app/target/*.jar app.jar

# Render define a variável de ambiente PORT dinamicamente
ENV PORT=8080
EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]

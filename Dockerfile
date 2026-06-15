# Etap 1: Budowanie aplikacji (Maven + Java 21)
FROM maven:3.9.6-eclipse-temurin-21 AS build
WORKDIR /app

# Kopiujemy pom.xml i pobieramy zależności (cache)
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Kopiujemy kod źródłowy i budujemy paczkę JAR (pomijając testy, bo przeszły już lokalnie)
COPY src ./src
RUN mvn clean package -DskipTests

# Etap 2: Uruchomienie aplikacji (Sama Java 21 JRE — lekki obraz)
FROM eclipse-temurin:21-jre
WORKDIR /app

# Kopiujemy zbudowany plik JAR z poprzedniego etapu
COPY --from=build /app/target/library-system-*.jar app.jar

# Uruchamiamy aplikację
ENTRYPOINT ["java", "-jar", "app.jar"]
# ─── Stage 1: Build the JAR with Maven ────────────────────────────────────────
FROM eclipse-temurin:21-jdk AS builder

# Install Maven
ARG MAVEN_VERSION=3.9.9
RUN apt-get update -q && apt-get install -y -q curl && \
    curl -fsSL https://archive.apache.org/dist/maven/maven-3/${MAVEN_VERSION}/binaries/apache-maven-${MAVEN_VERSION}-bin.tar.gz \
      | tar -xzC /opt && \
    ln -s /opt/apache-maven-${MAVEN_VERSION}/bin/mvn /usr/local/bin/mvn && \
    apt-get clean && rm -rf /var/lib/apt/lists/*

WORKDIR /build

# Copy pom.xml first to cache the dependency download layer
COPY pom.xml .
RUN mvn -B dependency:go-offline -q || true

# Copy source and build the JAR
COPY src ./src
RUN mvn -B -DskipTests clean package -q

# ─── Stage 2: Slim runtime image ───────────────────────────────────────────────
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=builder /build/target/rail-madad-ai-2.0.0.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]

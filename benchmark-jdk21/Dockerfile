FROM eclipse-temurin:21-jdk-jammy AS builder
WORKDIR /app

RUN apt-get update && \
    apt-get install -y maven && \
    apt-get clean && \
    rm -rf /var/lib/apt/lists/*

COPY pom.xml .
COPY src ./src
RUN mvn clean package -q

FROM eclipse-temurin:21-jre-jammy
WORKDIR /app
COPY --from=builder /app/target/benchmarks.jar benchmarks.jar

CMD java -jar benchmarks.jar \
    -rf json \
    -rff ${JMH_OUTPUT} \
    -wi ${WARMUP_ITERATIONS} \
    -i ${MEASUREMENT_ITERATIONS} \
    -f ${FORKS}
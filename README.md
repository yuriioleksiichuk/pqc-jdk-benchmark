# PQC JDK Benchmark

Reproducible performance benchmarks for NIST post-quantum cryptographic 
algorithms ML-KEM (FIPS 203), ML-DSA (FIPS 204), and SLH-DSA (FIPS 205) 
across JDK 17, JDK 21, and JDK 25 using Java Microbenchmark Harness (JMH).

## Overview

This project compares the performance of post-quantum cryptographic algorithms
across three LTS Java platform versions and two implementations:

- **BouncyCastle 1.83** — available on all JDK versions
- **Native JDK 25** — available only for ML-KEM and ML-DSA on JDK 25

The benchmarks are executed in isolated Docker containers to ensure
reproducibility and eliminate interference between runs.

## Algorithms and Parameter Sets

| Algorithm | Standard | Parameter Sets |
|-----------|----------|----------------|
| ML-KEM | FIPS 203 | ML-KEM-512, ML-KEM-768, ML-KEM-1024 |
| ML-DSA | FIPS 204 | ML-DSA-44, ML-DSA-65, ML-DSA-87 |
| SLH-DSA | FIPS 205 | SHA2-128S/F, SHA2-192S/F, SHA2-256S/F |

## Project Structure
```
pqc-jdk-benchmark/
├── benchmark-jdk17/          # JDK 17 benchmarks (BouncyCastle only)
│   ├── src/
│   ├── pom.xml
│   └── Dockerfile
├── benchmark-jdk21/          # JDK 21 benchmarks (BouncyCastle only)
│   ├── src/
│   ├── pom.xml
│   └── Dockerfile
├── benchmark-jdk25/          # JDK 25 benchmarks (BouncyCastle + Native)
│   ├── src/
│   ├── pom.xml
│   └── Dockerfile
├── results/                  # Benchmark results (JSON)
│   ├── jdk17/
│   ├── jdk21/
│   └── jdk25/
├── docker-compose.yml
├── run-all.sh
└── README.md
```

## Requirements

- Docker Engine 24.0+
- Docker Compose 2.20+
- 4 GB RAM recommended (SLH-DSA benchmarks are memory-intensive)
- ~2 hours for full benchmark suite

## Running the Benchmarks

### Full benchmark suite (all three JDK versions sequentially)
```bash
chmod +x run-all.sh
./run-all.sh
```

Containers are launched **sequentially** to avoid CPU contention.
Results are saved to `results/jdk17/`, `results/jdk21/`, `results/jdk25/`.

## License

MIT License — see [LICENSE](LICENSE) for details.
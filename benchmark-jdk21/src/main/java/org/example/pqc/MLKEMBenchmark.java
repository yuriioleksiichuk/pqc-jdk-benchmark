package org.example.pqc;

import org.bouncycastle.crypto.AsymmetricCipherKeyPair;
import org.bouncycastle.crypto.SecretWithEncapsulation;
import org.bouncycastle.pqc.crypto.mlkem.*;
import org.openjdk.jmh.annotations.*;

import java.security.SecureRandom;
import java.util.concurrent.TimeUnit;



@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.MICROSECONDS)
@State(Scope.Benchmark)
@Warmup(iterations = 5, time = 1, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 10, time = 1, timeUnit = TimeUnit.SECONDS)
@Fork(2)
public class MLKEMBenchmark {

    @Param({"ML-KEM-512", "ML-KEM-768", "ML-KEM-1024"})
    private String parameterSet;

    private MLKEMKeyGenerationParameters keyGenParams;
    private MLKEMPublicKeyParameters publicKey;
    private MLKEMPrivateKeyParameters privateKey;
    private byte[] encapsulated;
    private SecureRandom random;

    @Setup(Level.Trial)
    public void setup() {
        random = new SecureRandom();

        MLKEMParameters params = switch (parameterSet) {
            case "ML-KEM-512"  -> MLKEMParameters.ml_kem_512;
            case "ML-KEM-768"  -> MLKEMParameters.ml_kem_768;
            case "ML-KEM-1024" -> MLKEMParameters.ml_kem_1024;
            default -> throw new IllegalArgumentException(parameterSet);
        };

        keyGenParams = new MLKEMKeyGenerationParameters(random, params);

        MLKEMKeyPairGenerator kpg = new MLKEMKeyPairGenerator();
        kpg.init(keyGenParams);
        AsymmetricCipherKeyPair kp = kpg.generateKeyPair();

        publicKey  = (MLKEMPublicKeyParameters) kp.getPublic();
        privateKey = (MLKEMPrivateKeyParameters) kp.getPrivate();

        // Підготовка для decapsulation бенчмарку
        MLKEMGenerator generator = new MLKEMGenerator(random);
        SecretWithEncapsulation result = generator.generateEncapsulated(publicKey);
        encapsulated = result.getEncapsulation();
    }

    @Benchmark
    public AsymmetricCipherKeyPair keyGeneration() {
        MLKEMKeyPairGenerator kpg = new MLKEMKeyPairGenerator();
        kpg.init(keyGenParams);
        return kpg.generateKeyPair();
    }

    @Benchmark
    public SecretWithEncapsulation encapsulation() {
        MLKEMGenerator generator = new MLKEMGenerator(random);
        return generator.generateEncapsulated(publicKey);
    }

    @Benchmark
    public byte[] decapsulation() {
        MLKEMExtractor extractor = new MLKEMExtractor(privateKey);
        return extractor.extractSecret(encapsulated);
    }
}
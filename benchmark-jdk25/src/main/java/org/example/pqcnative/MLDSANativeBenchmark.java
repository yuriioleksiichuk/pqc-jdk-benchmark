package org.example.pqcnative;

import org.openjdk.jmh.annotations.*;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.SecureRandom;
import java.security.Signature;
import java.util.concurrent.TimeUnit;

@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.MICROSECONDS)
@State(Scope.Benchmark)
@Warmup(iterations = 5, time = 1, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 10, time = 1, timeUnit = TimeUnit.SECONDS)
@Fork(2)
public class MLDSANativeBenchmark {

    @Param({"ML-DSA-44", "ML-DSA-65", "ML-DSA-87"})
    private String parameterSet;

    @Param({"256", "1024", "65536"})
    private int messageSize;

    private KeyPair keyPair;
    private byte[] message;
    private byte[] signature;
    private Signature signer;
    private Signature verifier;
    private SecureRandom random;

    @Setup(Level.Trial)
    public void setup() throws Exception {
        random = SecureRandom.getInstance("NativePRNGNonBlocking");

        // Нативний JDK — без провайдера
        KeyPairGenerator kpg = KeyPairGenerator.getInstance(parameterSet);
        keyPair = kpg.generateKeyPair();

        message = new byte[messageSize];
        random.nextBytes(message);

        signer = Signature.getInstance(parameterSet);
        verifier = Signature.getInstance(parameterSet);

        signer.initSign(keyPair.getPrivate(), random);
        signer.update(message);
        signature = signer.sign();
    }

    @Benchmark
    public KeyPair keyGeneration() throws Exception {
        KeyPairGenerator kpg = KeyPairGenerator.getInstance(parameterSet);
        return kpg.generateKeyPair();
    }

    @Benchmark
    public byte[] signing() throws Exception {
        signer.initSign(keyPair.getPrivate(), random);
        signer.update(message);
        return signer.sign();
    }

    @Benchmark
    public boolean verification() throws Exception {
        verifier.initVerify(keyPair.getPublic());
        verifier.update(message);
        return verifier.verify(signature);
    }
}

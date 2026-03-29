package org.example.pqc;

import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.openjdk.jmh.annotations.*;

import java.security.*;
import java.util.concurrent.TimeUnit;


@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.MICROSECONDS)
@State(Scope.Benchmark)
@Warmup(iterations = 5, time = 1, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 10, time = 1, timeUnit = TimeUnit.SECONDS)
@Fork(2)
public class SLHDSABenchmark {

    // s = small signature (повільний підпис, малий розмір)
    // f = fast signing (швидкий підпис, великий розмір)
    // Беремо по одному представнику кожного рівня безпеки
    @Param({
            "SLH-DSA-SHA2-128S", "SLH-DSA-SHA2-128F",
            "SLH-DSA-SHA2-192S", "SLH-DSA-SHA2-192F",
            "SLH-DSA-SHA2-256S", "SLH-DSA-SHA2-256F"
    })
    private String parameterSet;

    @Param({"256", "1024", "65536"})
    private int messageSize;

    private KeyPair keyPair;
    private byte[] message;
    private byte[] signature;
    private Signature signer;
    private Signature verifier;

    @Setup(Level.Trial)
    public void setup() throws Exception {
        if (Security.getProvider("BC") == null) {
            Security.addProvider(new BouncyCastleProvider());
        }

        KeyPairGenerator kpg = KeyPairGenerator.getInstance(parameterSet, "BC");
        keyPair = kpg.generateKeyPair();

        message = new byte[messageSize];
        new SecureRandom().nextBytes(message);

        signer = Signature.getInstance(parameterSet, "BC");
        verifier = Signature.getInstance(parameterSet, "BC");

        // Підготовка підпису для verification бенчмарку
        signer.initSign(keyPair.getPrivate());
        signer.update(message);
        signature = signer.sign();

        // Скидаємо стан
        signer.initSign(keyPair.getPrivate());
        verifier.initVerify(keyPair.getPublic());
    }

    @Setup(Level.Invocation)
    public void setupInvocation() throws Exception {
        signer.initSign(keyPair.getPrivate());
        verifier.initVerify(keyPair.getPublic());
    }

    @Benchmark
    public KeyPair keyGeneration() throws Exception {
        KeyPairGenerator kpg = KeyPairGenerator.getInstance(parameterSet, "BC");
        return kpg.generateKeyPair();
    }

    @Benchmark
    public byte[] signing() throws Exception {
        signer.update(message);
        return signer.sign();
    }

    @Benchmark
    public boolean verification() throws Exception {
        verifier.update(message);
        return verifier.verify(signature);
    }
}

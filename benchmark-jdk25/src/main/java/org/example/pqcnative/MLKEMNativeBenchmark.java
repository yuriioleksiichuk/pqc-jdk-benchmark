package org.example.pqcnative;

import org.openjdk.jmh.annotations.*;

import javax.crypto.KEM;
import javax.crypto.SecretKey;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.util.concurrent.TimeUnit;

@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.MICROSECONDS)
@State(Scope.Benchmark)
@Warmup(iterations = 5, time = 1, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 10, time = 1, timeUnit = TimeUnit.SECONDS)
@Fork(2)
public class MLKEMNativeBenchmark {

    @Param({"ML-KEM-512", "ML-KEM-768", "ML-KEM-1024"})
    private String parameterSet;

    private KeyPairGenerator keyPairGenerator;
    private KeyPair keyPair;
    private byte[] encapsulated;

    @Setup(Level.Trial)
    public void setup() throws Exception {
        // Без BC провайдера — тільки JDK native
        keyPairGenerator = KeyPairGenerator.getInstance(parameterSet);
        keyPair = keyPairGenerator.generateKeyPair();

        KEM kem = KEM.getInstance(parameterSet);
        KEM.Encapsulator enc = kem.newEncapsulator(keyPair.getPublic());
        KEM.Encapsulated result = enc.encapsulate();
        encapsulated = result.encapsulation();
    }

    @Benchmark
    public KeyPair keyGeneration() throws Exception {
        return keyPairGenerator.generateKeyPair();
    }

    @Benchmark
    public KEM.Encapsulated encapsulation() throws Exception {
        KEM kem = KEM.getInstance(parameterSet);
        KEM.Encapsulator enc = kem.newEncapsulator(keyPair.getPublic());
        return enc.encapsulate();
    }

    @Benchmark
    public SecretKey decapsulation() throws Exception {
        KEM kem = KEM.getInstance(parameterSet);
        KEM.Decapsulator dec = kem.newDecapsulator(keyPair.getPrivate());
        return dec.decapsulate(encapsulated);
    }
}

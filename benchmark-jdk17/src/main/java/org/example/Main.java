package org.example;

import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.bouncycastle.pqc.jcajce.provider.BouncyCastlePQCProvider;
import org.openjdk.jmh.runner.Runner;
import org.openjdk.jmh.runner.options.Options;
import org.openjdk.jmh.runner.options.OptionsBuilder;

import java.security.*;

public class Main {
    public static void main(String[] args) throws Exception {
        Security.addProvider(new BouncyCastleProvider());

        String[] algorithms = {
                "ML-DSA-44", "ML-DSA-65", "ML-DSA-87",
                "SLH-DSA-SHA2-128S", "SLH-DSA-SHA2-128F",
                "SLH-DSA-SHA2-192S", "SLH-DSA-SHA2-192F",
                "SLH-DSA-SHA2-256S", "SLH-DSA-SHA2-256F"
        };

        byte[] message = "benchmark".getBytes();

        System.out.printf("%-25s %10s %12s %10s%n",
                "Algorithm", "PublicKey", "PrivateKey", "Signature");

        for (String alg : algorithms) {
            KeyPairGenerator kpg = KeyPairGenerator.getInstance(alg, "BC");
            KeyPair kp = kpg.generateKeyPair();

            Signature sig = Signature.getInstance(alg, "BC");
            sig.initSign(kp.getPrivate());
            sig.update(message);
            byte[] signature = sig.sign();

            System.out.printf("%-25s %10d %12d %10d%n",
                    alg,
                    kp.getPublic().getEncoded().length,
                    kp.getPrivate().getEncoded().length,
                    signature.length);
        }


        /*Options opt = new OptionsBuilder()
                .include(".*Benchmark.*")
                .warmupIterations(3)
                .measurementIterations(5)
                .forks(1)
                .build();
        new Runner(opt).run();*/
    }
}

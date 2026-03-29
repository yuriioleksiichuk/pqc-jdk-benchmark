package org.example;

import org.openjdk.jmh.runner.Runner;
import org.openjdk.jmh.runner.RunnerException;
import org.openjdk.jmh.runner.options.Options;
import org.openjdk.jmh.runner.options.OptionsBuilder;

import java.security.Provider;
import java.security.Security;

public class Main {
    static void main() {
        /*System.out.println("JDK version: " + System.getProperty("java.version"));
        System.out.println();

        for (Provider provider : Security.getProviders()) {
            boolean hasRelevant = provider.getServices().stream()
                    .anyMatch(s -> s.getAlgorithm().contains("ML-") ||
                            s.getAlgorithm().contains("SLH") ||
                            s.getAlgorithm().contains("DSA") ||
                            s.getAlgorithm().contains("KEM"));

            if (!hasRelevant) continue;

            System.out.println("=== Provider: " + provider.getName() + " ===");

            for (String type : new String[]{"KeyPairGenerator", "Signature", "KEM"}) {
                provider.getServices().stream()
                        .filter(s -> s.getType().equals(type))
                        .filter(s -> s.getAlgorithm().contains("ML-") ||
                                s.getAlgorithm().contains("SLH") ||
                                s.getAlgorithm().contains("slh"))
                        .map(Provider.Service::getAlgorithm)
                        .sorted()
                        .forEach(a -> System.out.println("  " + type + ": " + a));
            }
            System.out.println();
        }*/

        Options opt = new OptionsBuilder()
                .include(".*Benchmark.*")
                .warmupIterations(5)
                .measurementIterations(10)
                .forks(2)
                .build();
        try {
            new Runner(opt).run();
        } catch (RunnerException e) {
            throw new RuntimeException(e);
        }

    }
}

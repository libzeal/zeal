package io.github.libzeal.zeal.assertion.config;

import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Fork;
import org.openjdk.jmh.annotations.Measurement;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.OutputTimeUnit;
import org.openjdk.jmh.annotations.Warmup;

import java.util.concurrent.TimeUnit;

// The configuration is only read once, so every measurement needs a new JVM
@BenchmarkMode(Mode.SingleShotTime)
@OutputTimeUnit(TimeUnit.MICROSECONDS)
@Fork(20)
@Warmup(iterations = 0)
@Measurement(iterations = 1)
public class FirstUseBenchmark {

    @Benchmark
    public Object defaults() {
        return AssertionConfiguration.defaults();
    }

    @Benchmark
    public Object current() {
        return AssertionConfiguration.current();
    }

    @Benchmark
    @Fork(value = 20, jvmArgsAppend = {
            "-Dzeal.evaluation.timing=true",
            "-Dzeal.report.exception.text.maximum-line-width=80",
            "-Dzeal.report.exception.color=true"
    })
    public Object currentWithSettings() {
        return AssertionConfiguration.current();
    }
}

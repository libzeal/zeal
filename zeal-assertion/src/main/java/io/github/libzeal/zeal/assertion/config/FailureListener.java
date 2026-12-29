package io.github.libzeal.zeal.assertion.config;

@FunctionalInterface
public interface FailureListener {

    void onFailure(ReportedFailure failure);
}

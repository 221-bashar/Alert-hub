package com.mst.alerthub.metric;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Metric rules: label, threshold, time window. Owner: Member C. */
@SpringBootApplication
public class MetricApplication {

    public static void main(String[] args) {
        SpringApplication.run(MetricApplication.class, args);
    }
}

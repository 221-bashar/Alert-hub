package com.mst.alerthub.common.kafka;

import com.mst.alerthub.common.model.LogLevel;

import java.time.Instant;

/** One log line, sent to the logs topic and saved by the Logger in MongoDB. */
public record LogMessage(Instant timestamp, String serviceName, LogLevel logLevel, String message) {

    public static LogMessage info(String serviceName, String message) {
        return new LogMessage(Instant.now(), serviceName, LogLevel.INFO, message);
    }

    public static LogMessage error(String serviceName, String message) {
        return new LogMessage(Instant.now(), serviceName, LogLevel.ERROR, message);
    }
}

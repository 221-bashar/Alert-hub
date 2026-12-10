package com.mst.alerthub.common.kafka;

/** Topic names. Use these constants, never the strings, so a rename happens in one place. */
public final class KafkaTopics {

    /** Action service (scheduler or manual trigger) -> Processor. Message: {@link JobMessage}. */
    public static final String JOBS = "jobs";

    /** Processor, Evaluation -> Email sender. Message: {@link NotificationMessage}. */
    public static final String EMAIL = "email";

    /** Processor -> SMS sender. Message: {@link NotificationMessage}. */
    public static final String SMS = "sms";

    /** Processor, Email sender, SMS sender -> Logger. Message: {@link LogMessage}. */
    public static final String LOGS = "logs";

    private KafkaTopics() {
    }
}

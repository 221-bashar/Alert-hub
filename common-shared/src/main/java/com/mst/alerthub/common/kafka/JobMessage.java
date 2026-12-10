package com.mst.alerthub.common.kafka;

/**
 * Asks the Processor to check one action now.
 *
 * @param actionId the action to check
 * @param manual   true when a user pressed "trigger" (skips the time, day and enabled checks)
 */
public record JobMessage(Long actionId, boolean manual) {
}

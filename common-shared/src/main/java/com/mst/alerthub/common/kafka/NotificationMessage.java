package com.mst.alerthub.common.kafka;

import com.mst.alerthub.common.model.ActionType;

/**
 * One email or SMS to send.
 *
 * @param type    EMAIL or SMS
 * @param to      email address or phone number
 * @param message the text to send
 * @param source  who asked for it, e.g. "processor" or "evaluation"
 */
public record NotificationMessage(ActionType type, String to, String message, String source) {
}

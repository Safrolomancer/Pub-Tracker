package com.pubtracker.service

/** Outcome of a create, update or delete in a service; the console turns each value into a message. */
enum class ChangeResult {
    SUCCESS,
    INVALID_ID,
    BLANK_NAME,
    BLANK_LOCATION,
    DUPLICATE_ID,
    NOT_FOUND,
    HAS_VISITS,
    USER_NOT_FOUND,
    PUB_NOT_FOUND,
    INVALID_RATING,
}

package com.redis.event.redissub;

public record EventSpec(
    long seq,
    String name
) {
}

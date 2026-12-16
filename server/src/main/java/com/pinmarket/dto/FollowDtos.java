package com.pinmarket.dto;

import java.time.Instant;
import java.util.List;

public final class FollowDtos {
    private FollowDtos() {}

    public record SubscriberDto(
        String id,
        String name,
        String role,
        Instant followedAt
    ) {}

    public record SubscriberResponse(
        long count,
        List<SubscriberDto> subscribers
    ) {}
}

package com.community.groupbuy.domain;

import java.time.LocalDateTime;

public final class ActivityStateMachine {
    private ActivityStateMachine() {
    }

    public static ActivityStatus statusAt(LocalDateTime startAt, LocalDateTime endAt, LocalDateTime now) {
        if (now.isBefore(startAt)) {
            return ActivityStatus.NOT_STARTED;
        }
        if (now.isBefore(endAt)) {
            return ActivityStatus.RUNNING;
        }
        return ActivityStatus.ENDED;
    }
}

package com.community.groupbuy.domain;

import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ActivityStateMachineTest {

    @Test
    void calculatesActivityStatusByTimeWindow() {
        LocalDateTime startAt = LocalDateTime.of(2026, 5, 1, 9, 0);
        LocalDateTime endAt = LocalDateTime.of(2026, 5, 8, 9, 0);

        assertEquals(ActivityStatus.NOT_STARTED, ActivityStateMachine.statusAt(startAt, endAt, startAt.minusSeconds(1)));
        assertEquals(ActivityStatus.RUNNING, ActivityStateMachine.statusAt(startAt, endAt, startAt));
        assertEquals(ActivityStatus.ENDED, ActivityStateMachine.statusAt(startAt, endAt, endAt));
    }
}

package com.kuronami.ricetomeetyou.work;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class WorkMissRulesTest {

    @Test
    void missRollsBackProgressAndFreezesForDuration() {
        WorkMissRules.Penalty penalty = WorkMissRules.apply(5000L, 5000L, 0.1F, 10000L, 3000L);
        assertEquals(4500L, penalty.elapsedAfterRollback());
        assertEquals(13000L, penalty.frozenUntilMillis());
        assertEquals(3000L, WorkMissRules.remainingFreeze(13000L, 10000L));
    }

    @Test
    void freezeExpiresAndRollbackClampsAtZero() {
        WorkMissRules.Penalty penalty = WorkMissRules.apply(100L, 5000L, 0.1F, 1000L, 3000L);
        assertEquals(0L, penalty.elapsedAfterRollback());
        assertEquals(0L, WorkMissRules.remainingFreeze(4000L, 9000L));
    }

    @Test
    void restartFromBeginningResetsElapsedToZeroAndAppliesFreeze() {
        WorkMissRules.Penalty penalty = WorkMissRules.restartFromBeginning(10000L, 650L);
        assertEquals(0L, penalty.elapsedAfterRollback());
        assertEquals(10650L, penalty.frozenUntilMillis());
        assertEquals(650L, WorkMissRules.remainingFreeze(penalty.frozenUntilMillis(), 10000L));
    }
}

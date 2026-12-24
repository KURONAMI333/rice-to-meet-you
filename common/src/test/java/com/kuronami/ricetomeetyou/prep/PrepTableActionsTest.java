package com.kuronami.ricetomeetyou.prep;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.kuronami.ricetomeetyou.prep.PrepTableActions.Action;
import com.kuronami.ricetomeetyou.prep.PrepTableActions.Held;
import com.kuronami.ricetomeetyou.prep.PrepTableActions.Hit;
import com.kuronami.ricetomeetyou.prep.PrepTableActions.Row;

class PrepTableActionsTest {

    @Test
    void everyRowResolvesToItsOwnAction() {
        for (Row row : PrepTableActions.rows()) {
            assertEquals(row.action(), PrepTableActions.actionFor(row.held(), row.sneaking(), row.hit()),
                    "row " + row);
        }
    }

    @Test
    void theTableCoversEveryCombinationExactlyOnce() {
        Set<String> keys = new HashSet<>();
        int combinations = Held.values().length * 2 * Hit.values().length;
        assertEquals(combinations, PrepTableActions.rows().size());
        for (Row row : PrepTableActions.rows()) {
            assertTrue(keys.add(row.held() + "/" + row.sneaking() + "/" + row.hit()));
        }
        assertEquals(combinations, keys.size());
    }

    @Test
    void theDocumentedRowsHaveTheirExpectedActions() {
        assertEquals(Action.TAKE_TOOL, PrepTableActions.actionFor(Held.EMPTY, false, Hit.TOOL));
        assertEquals(Action.TAKE_MATERIAL, PrepTableActions.actionFor(Held.EMPTY, true, Hit.MATERIAL));
        assertEquals(Action.START_WORK, PrepTableActions.actionFor(Held.EMPTY, false, Hit.MATERIAL));
        assertEquals(Action.PLACE_TOOL, PrepTableActions.actionFor(Held.TOOL, false, Hit.EMPTY));
        assertEquals(Action.PLACE_TOOL, PrepTableActions.actionFor(Held.TOOL, true, Hit.EMPTY));
        assertEquals(Action.START_WORK, PrepTableActions.actionFor(Held.TOOL, false, Hit.MATERIAL));
        assertEquals(Action.PLACE_ON_VESSEL, PrepTableActions.actionFor(Held.DISH, false, Hit.VESSEL));
        assertEquals(Action.PLACE_MATERIAL, PrepTableActions.actionFor(Held.MATERIAL, false, Hit.EMPTY));
        assertNotNull(List.of(PrepTableActions.rows().toArray()));
    }

    private static void assertTrue(boolean value) {
        org.junit.jupiter.api.Assertions.assertTrue(value);
    }
}

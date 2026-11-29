package com.rekans.pk;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;

public final class QueueUtilsTest {
    private QueueUtilsTest() {
    }

    public static void main(String[] args) {
        check(QueueUtils.dedupe(Arrays.asList("a", "b", "a", "", null, "c")).equals(Arrays.asList("a", "b", "c")), "dedupe");

        ArrayList<String> rotated = QueueUtils.selectedFirst(Arrays.asList("a", "b", "c", "d"), "c");
        check(rotated.equals(Arrays.asList("c", "d", "a", "b")), "selectedFirst rotation: " + rotated);

        ArrayList<String> unchanged = QueueUtils.selectedFirst(Arrays.asList("a", "b", "c"), "a");
        check(unchanged.equals(Arrays.asList("a", "b", "c")), "selectedFirst first item");

        String serialized = QueueUtils.serializeIds(Arrays.asList("a", "b", "a", "c"));
        check("a\nb\nc".equals(serialized), "serializeIds: " + serialized);
        check(QueueUtils.deserializeIds(serialized).equals(Arrays.asList("a", "b", "c")), "deserializeIds");

        QueueUtils.RestoredQueue restored = QueueUtils.restoreQueue(
                Arrays.asList("a", "missing", "b"),
                new HashSet<String>(Arrays.asList("a", "b")),
                2);
        check(restored.ids.equals(Arrays.asList("a", "b")), "restoreQueue ids: " + restored.ids);
        check(restored.index == 1, "restoreQueue index: " + restored.index);
        check(restored.skipped == 1, "restoreQueue skipped: " + restored.skipped);

        System.out.println("QueueUtilsTest: 6 checks passed");
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}

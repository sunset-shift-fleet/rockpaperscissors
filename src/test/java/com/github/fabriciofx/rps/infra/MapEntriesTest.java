package com.github.fabriciofx.rps.infra;

import java.util.Map;
import org.hamcrest.MatcherAssert;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * Characterization tests for MapEntries and MapEntry.
 *
 * @since 1.2
 * @checkstyle JavadocMethodCheck (500 lines)
 */
@SuppressWarnings("unchecked")
public final class MapEntriesTest {
    @Test
    public void readsEntries() {
        final Map<String, Integer> map = new MapEntries<>(
            new MapEntry<>("a", 1),
            new MapEntry<>("b", 2)
        );
        MatcherAssert.assertThat(map.size(), Matchers.equalTo(2));
        MatcherAssert.assertThat(map.isEmpty(), Matchers.equalTo(false));
        MatcherAssert.assertThat(map.get("a"), Matchers.equalTo(1));
        MatcherAssert.assertThat(map.get("b"), Matchers.equalTo(2));
        MatcherAssert.assertThat(map.get("z"), Matchers.nullValue());
        MatcherAssert.assertThat(map.containsKey("a"), Matchers.equalTo(true));
        MatcherAssert.assertThat(map.containsKey("z"), Matchers.equalTo(false));
        MatcherAssert.assertThat(map.containsValue(2), Matchers.equalTo(true));
        MatcherAssert.assertThat(map.containsValue(9), Matchers.equalTo(false));
        MatcherAssert.assertThat(
            map.keySet(), Matchers.containsInAnyOrder("a", "b")
        );
        MatcherAssert.assertThat(
            map.values(), Matchers.containsInAnyOrder(1, 2)
        );
        MatcherAssert.assertThat(map.entrySet().size(), Matchers.equalTo(2));
    }

    @Test
    public void emptyMap() {
        final Map<String, Integer> map = new MapEntries<>();
        MatcherAssert.assertThat(map.isEmpty(), Matchers.equalTo(true));
        MatcherAssert.assertThat(map.size(), Matchers.equalTo(0));
    }

    @Test
    public void mutationIsUnsupported() {
        final Map<String, Integer> map = new MapEntries<>(
            new MapEntry<>("a", 1)
        );
        Assertions.assertThrows(
            UnsupportedOperationException.class, () -> map.put("b", 2)
        );
        Assertions.assertThrows(
            UnsupportedOperationException.class, () -> map.remove("a")
        );
        Assertions.assertThrows(
            UnsupportedOperationException.class, map::clear
        );
        Assertions.assertThrows(
            UnsupportedOperationException.class,
            () -> map.putAll(new MapEntries<String, Integer>())
        );
    }

    @Test
    public void duplicateKeysFail() {
        Assertions.assertThrows(
            IllegalStateException.class,
            () -> new MapEntries<>(
                new MapEntry<>("a", 1),
                new MapEntry<>("a", 2)
            )
        );
    }

    @Test
    public void nullValueFails() {
        Assertions.assertThrows(
            NullPointerException.class,
            () -> new MapEntries<>(new MapEntry<String, Integer>("a", null))
        );
    }

    @Test
    public void entryAccessors() {
        final Map.Entry<String, Integer> entry = new MapEntry<>("k", 7);
        MatcherAssert.assertThat(entry.getKey(), Matchers.equalTo("k"));
        MatcherAssert.assertThat(entry.getValue(), Matchers.equalTo(7));
        Assertions.assertThrows(
            UnsupportedOperationException.class, () -> entry.setValue(8)
        );
    }
}

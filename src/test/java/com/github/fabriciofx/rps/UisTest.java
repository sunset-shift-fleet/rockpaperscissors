package com.github.fabriciofx.rps;

import com.github.fabriciofx.rps.infra.MapEntries;
import com.github.fabriciofx.rps.infra.MapEntry;
import com.github.fabriciofx.rps.match.PrintedMatch;
import com.github.fabriciofx.rps.ui.Cli;
import com.github.fabriciofx.rps.ui.FilteredUi;
import com.github.fabriciofx.rps.ui.Gui;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Queue;
import org.hamcrest.MatcherAssert;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * Characterization tests for Uis, Attempts, PrintedMatch, Cli, FilteredUi,
 * Gui and RockPaperScissors.
 *
 * @since 1.0
 * @checkstyle JavadocMethodCheck (500 lines)
 * @checkstyle ClassDataAbstractionCouplingCheck (500 lines)
 */
@SuppressWarnings("unchecked")
public final class UisTest {
    @Test
    public void defaultWhenNoArgs() throws Exception {
        final Ui def = new Stub("def");
        MatcherAssert.assertThat(
            new Uis(
                new MapEntry<>("--def", def),
                new MapEntries<>(new MapEntry<>("--x", new Stub("x")))
            ).ui(),
            Matchers.sameInstance(def)
        );
    }

    @Test
    public void selectsByNameContainedInArgument() throws Exception {
        final Ui other = new Stub("gui");
        MatcherAssert.assertThat(
            new Uis(
                new MapEntry<>("--def", new Stub("def")),
                new MapEntries<>(new MapEntry<>("--gui", other)),
                "--gui"
            ).ui(),
            Matchers.sameInstance(other)
        );
        MatcherAssert.assertThat(
            new Uis(
                new MapEntry<>("--def", new Stub("def")),
                new MapEntries<>(new MapEntry<>("--gui", other)),
                Arrays.asList("--gui", "ignored")
            ).ui(),
            Matchers.sameInstance(other)
        );
    }

    @Test
    public void unknownArgumentFails() {
        final IOException ex = Assertions.assertThrows(
            IOException.class,
            () -> new Uis(
                new MapEntry<>("--def", new Stub("def")),
                new MapEntries<>(new MapEntry<>("--gui", new Stub("gui"))),
                "--nope"
            ).ui()
        );
        MatcherAssert.assertThat(
            ex.getMessage(),
            Matchers.equalTo("User interface '--nope' not found!")
        );
    }

    @Test
    public void defaultIsNotMatchedByArgument() {
        // Looks like a bug: explicitly passing the default's flag fails
        // when it is not among the registered interfaces.
        Assertions.assertThrows(
            IOException.class,
            () -> new Uis(
                new MapEntry<>("--cli", new Stub("console")),
                new MapEntries<>(new MapEntry<>("--gui", new Stub("gui"))),
                "--cli"
            ).ui()
        );
    }

    @Test
    public void attemptsRunsMatchMaxTimes() {
        final int[] count = {0};
        final Match match = () -> {
            count[0] += 1;
            return () -> "r";
        };
        MatcherAssert.assertThat(
            new Attempts(match, 3).matches(), Matchers.equalTo(true)
        );
        MatcherAssert.assertThat(count[0], Matchers.equalTo(3));
        MatcherAssert.assertThat(
            new Attempts(match, 0).matches(), Matchers.equalTo(true)
        );
        MatcherAssert.assertThat(count[0], Matchers.equalTo(3));
    }

    @Test
    public void printedMatchShowsResult() {
        final Stub ui = new Stub("s");
        final ResultMatch result = () -> "outcome";
        MatcherAssert.assertThat(
            new PrintedMatch(() -> result, ui).result(),
            Matchers.sameInstance(result)
        );
        MatcherAssert.assertThat(ui.shown, Matchers.contains("outcome"));
    }

    @Test
    public void cliBasics() {
        final ByteArrayOutputStream out = new ByteArrayOutputStream();
        final Ui cli = new Cli(
            new ByteArrayInputStream("word other".getBytes(StandardCharsets.UTF_8)),
            out
        );
        MatcherAssert.assertThat(cli.name(), Matchers.equalTo("console"));
        cli.show("hi");
        MatcherAssert.assertThat(
            new String(out.toByteArray(), StandardCharsets.UTF_8),
            Matchers.equalTo("hi")
        );
        MatcherAssert.assertThat(cli.value("? "), Matchers.equalTo("word"));
        MatcherAssert.assertThat(
            new String(out.toByteArray(), StandardCharsets.UTF_8),
            Matchers.equalTo("hi? ")
        );
        // Second read finds nothing: the first Scanner consumed the stream.
        Assertions.assertThrows(NoSuchElementException.class, () -> cli.value(""));
    }

    @Test
    public void filteredUiRetriesUntilValid() {
        final Stub origin = new Stub("o", "x", "yy", "r");
        final Ui filtered = new FilteredUi(origin, "[rps]");
        MatcherAssert.assertThat(filtered.name(), Matchers.equalTo("filtered"));
        MatcherAssert.assertThat(filtered.value("q"), Matchers.equalTo("r"));
        MatcherAssert.assertThat(
            origin.shown,
            Matchers.contains(
                "Invalid input 'x'. Try it again.\n",
                "Invalid input 'yy'. Try it again.\n"
            )
        );
        filtered.show("msg");
        MatcherAssert.assertThat(origin.shown.get(2), Matchers.equalTo("msg"));
    }

    @Test
    public void guiName() {
        MatcherAssert.assertThat(new Gui().name(), Matchers.equalTo("gui"));
    }

    @Test
    public void gameFailsWithUnknownUi() {
        Assertions.assertThrows(
            IOException.class,
            () -> new RockPaperScissors("--nope").run()
        );
    }

    @Test
    public void gameFailsOnSecondHumanReadWithCli() throws Exception {
        final InputStream oldin = System.in;
        final PrintStream oldout = System.out;
        final ByteArrayOutputStream out = new ByteArrayOutputStream();
        try {
            System.setIn(
                new ByteArrayInputStream("r\nr\nr\n".getBytes(StandardCharsets.UTF_8))
            );
            System.setOut(new PrintStream(out, true));
            // Looks like a bug: Cli creates a new Scanner for every read, so
            // only the first move can be read from a single input stream.
            Assertions.assertThrows(
                NoSuchElementException.class,
                () -> new RockPaperScissors().run()
            );
        } finally {
            System.setIn(oldin);
            System.setOut(oldout);
        }
        MatcherAssert.assertThat(
            new String(out.toByteArray(), StandardCharsets.UTF_8),
            Matchers.startsWith("What is your move (Rock, Paper or Scissors)? ")
        );
    }

    /**
     * Stub user interface.
     */
    private static final class Stub implements Ui {
        private final String nme;
        private final Queue<String> values = new LinkedList<>();
        private final List<String> shown = new ArrayList<>(2);

        Stub(final String name, final String... vals) {
            this.nme = name;
            this.values.addAll(Arrays.asList(vals));
        }

        @Override
        public String name() {
            return this.nme;
        }

        @Override
        public void show(final String message) {
            this.shown.add(message);
        }

        @Override
        public String value(final String message) {
            return this.values.remove();
        }
    }
}

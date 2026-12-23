package com.github.fabriciofx.rps.player;

import com.github.fabriciofx.rps.Moves;
import com.github.fabriciofx.rps.Player;
import com.github.fabriciofx.rps.move.SmartMoves;
import com.github.fabriciofx.rps.ui.Cli;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.NoSuchElementException;
import org.hamcrest.MatcherAssert;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * Characterization tests for Computer, Human and FakePlayer.
 *
 * @since 1.0
 * @checkstyle JavadocMethodCheck (500 lines)
 */
public final class PlayersTest {
    @Test
    public void fakePlayer() {
        final Player player = new FakePlayer(Moves.PAPER);
        MatcherAssert.assertThat(player.name(), Matchers.equalTo("Player 1"));
        MatcherAssert.assertThat(player.move(), Matchers.sameInstance(Moves.PAPER));
        MatcherAssert.assertThat(
            new FakePlayer(2, Moves.ROCK).name(), Matchers.equalTo("Player 2")
        );
    }

    @Test
    public void computerName() {
        MatcherAssert.assertThat(
            new Computer().name(), Matchers.equalTo("The Computer")
        );
    }

    @Test
    public void computerUsesInjectedMoves() {
        final Player computer = new Computer(
            new SmartMoves(Moves.SCISSORS, Moves.SCISSORS, Moves.SCISSORS)
        );
        MatcherAssert.assertThat(
            computer.move(), Matchers.sameInstance(Moves.SCISSORS)
        );
    }

    @Test
    public void computerDefaultMoveIsOneOfThree() {
        MatcherAssert.assertThat(
            new Computer().move(),
            Matchers.anyOf(
                Matchers.sameInstance(Moves.ROCK),
                Matchers.sameInstance(Moves.PAPER),
                Matchers.sameInstance(Moves.SCISSORS)
            )
        );
    }

    @Test
    public void humanName() {
        MatcherAssert.assertThat(
            new Human(new Cli(input(""), new ByteArrayOutputStream())).name(),
            Matchers.equalTo("You")
        );
    }

    @Test
    public void humanReadsMove() {
        final ByteArrayOutputStream out = new ByteArrayOutputStream();
        final Player human = new Human(new Cli(input("p\n"), out));
        MatcherAssert.assertThat(human.move().code(), Matchers.equalTo(1));
        MatcherAssert.assertThat(
            new String(out.toByteArray(), StandardCharsets.UTF_8),
            Matchers.equalTo("What is your move (Rock, Paper or Scissors)? ")
        );
    }

    @Test
    public void humanRejectsInvalidThenFailsOnExhaustedInput() {
        // Looks like a bug: Cli builds a new Scanner per read, which buffers
        // the whole stream, so the retry finds no input left.
        final ByteArrayOutputStream out = new ByteArrayOutputStream();
        final Player human = new Human(new Cli(input("x\np\n"), out));
        Assertions.assertThrows(NoSuchElementException.class, human::move);
        MatcherAssert.assertThat(
            new String(out.toByteArray(), StandardCharsets.UTF_8),
            Matchers.containsString("Invalid input 'x'. Try it again.\n")
        );
    }

    private static ByteArrayInputStream input(final String text) {
        return new ByteArrayInputStream(text.getBytes(StandardCharsets.UTF_8));
    }
}

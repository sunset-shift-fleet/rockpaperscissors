package com.github.fabriciofx.rps.move;

import com.github.fabriciofx.rps.Move;
import com.github.fabriciofx.rps.Moves;
import org.hamcrest.MatcherAssert;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * Characterization tests for SmartMoves, SafeMoves, SafeMove, StringAsMove
 * and the invalid move exceptions.
 *
 * @since 1.0
 * @checkstyle JavadocMethodCheck (500 lines)
 */
public final class MovesTest {
    @Test
    public void smartMovesByCode() {
        final Moves moves = new SmartMoves();
        MatcherAssert.assertThat(moves.move(0), Matchers.sameInstance(Moves.ROCK));
        MatcherAssert.assertThat(moves.move(1), Matchers.sameInstance(Moves.PAPER));
        MatcherAssert.assertThat(
            moves.move(2), Matchers.sameInstance(Moves.SCISSORS)
        );
    }

    @Test
    public void smartMovesOutOfRange() {
        Assertions.assertThrows(
            IndexOutOfBoundsException.class, () -> new SmartMoves().move(3)
        );
        Assertions.assertThrows(
            IndexOutOfBoundsException.class, () -> new SmartMoves().move(-1)
        );
    }

    @Test
    public void smartMovesCustom() {
        MatcherAssert.assertThat(
            new SmartMoves(Moves.PAPER).move(0),
            Matchers.sameInstance(Moves.PAPER)
        );
    }

    @Test
    public void safeMovesDelegates() {
        MatcherAssert.assertThat(
            new SafeMoves(new SmartMoves()).move(1),
            Matchers.sameInstance(Moves.PAPER)
        );
    }

    @Test
    public void safeMovesRejectsNegativeAndHigh() {
        final InvalidMoveCodeException neg = Assertions.assertThrows(
            InvalidMoveCodeException.class,
            () -> new SafeMoves(new SmartMoves()).move(-1)
        );
        MatcherAssert.assertThat(
            neg.getMessage(),
            Matchers.equalTo(
                "invalid move code (-1). The code must be something between 0 or 2"
            )
        );
        Assertions.assertThrows(
            InvalidMoveCodeException.class,
            () -> new SafeMoves(new SmartMoves()).move(4)
        );
    }

    @Test
    public void safeMovesAcceptsThreeButDelegateFails() {
        // Looks like a bug: SafeMoves allows 3, the underlying list does not.
        Assertions.assertThrows(
            IndexOutOfBoundsException.class,
            () -> new SafeMoves(new SmartMoves()).move(3)
        );
    }

    @Test
    public void safeMovesNullOrigin() {
        final InvalidMovesException ex = Assertions.assertThrows(
            InvalidMovesException.class,
            () -> new SafeMoves(null).move(0)
        );
        MatcherAssert.assertThat(
            ex.getMessage(), Matchers.equalTo("moves is invalid (null)")
        );
    }

    @Test
    public void safeMoveDelegates() {
        final Move move = new SafeMove(Moves.PAPER);
        MatcherAssert.assertThat(move.code(), Matchers.equalTo(1));
        MatcherAssert.assertThat(
            move.compareTo(Moves.PAPER), Matchers.equalTo(0)
        );
        MatcherAssert.assertThat(
            move.compareTo(Moves.ROCK), Matchers.equalTo(-1)
        );
        MatcherAssert.assertThat(
            move.compareTo(Moves.SCISSORS), Matchers.equalTo(1)
        );
    }

    @Test
    public void safeMoveNull() {
        final InvalidMoveException ex = Assertions.assertThrows(
            InvalidMoveException.class,
            () -> new SafeMove(null).code()
        );
        MatcherAssert.assertThat(
            ex.getMessage(), Matchers.equalTo("move is invalid (null)")
        );
        Assertions.assertThrows(
            InvalidMoveException.class,
            () -> new SafeMove(null).compareTo(Moves.ROCK)
        );
        Assertions.assertThrows(
            InvalidMoveException.class,
            () -> new SafeMove(Moves.ROCK).compareTo(null)
        );
    }

    @Test
    public void stringAsMoveCodes() {
        MatcherAssert.assertThat(new StringAsMove("r").code(), Matchers.equalTo(0));
        MatcherAssert.assertThat(new StringAsMove("R").code(), Matchers.equalTo(0));
        MatcherAssert.assertThat(new StringAsMove("p").code(), Matchers.equalTo(1));
        MatcherAssert.assertThat(new StringAsMove("P").code(), Matchers.equalTo(1));
        MatcherAssert.assertThat(new StringAsMove("s").code(), Matchers.equalTo(2));
        MatcherAssert.assertThat(
            new StringAsMove("Scissors").code(), Matchers.equalTo(2)
        );
        // Unknown first letter silently maps to rock.
        MatcherAssert.assertThat(new StringAsMove("x").code(), Matchers.equalTo(0));
    }

    @Test
    public void stringAsMoveNames() {
        MatcherAssert.assertThat(
            new StringAsMove("r").toString(), Matchers.equalTo("Rock")
        );
        MatcherAssert.assertThat(
            new StringAsMove("p").toString(), Matchers.equalTo("Paper")
        );
        MatcherAssert.assertThat(
            new StringAsMove("s").toString(), Matchers.equalTo("Scissors")
        );
    }

    @Test
    public void stringAsMoveCompare() {
        MatcherAssert.assertThat(
            new StringAsMove("r").compareTo(Moves.ROCK), Matchers.equalTo(0)
        );
        MatcherAssert.assertThat(
            new StringAsMove("r").compareTo(Moves.SCISSORS), Matchers.equalTo(-1)
        );
        MatcherAssert.assertThat(
            new StringAsMove("r").compareTo(Moves.PAPER), Matchers.equalTo(1)
        );
    }

    @Test
    public void stringAsMoveEmptyFails() {
        Assertions.assertThrows(
            StringIndexOutOfBoundsException.class,
            () -> new StringAsMove("").code()
        );
    }

    @Test
    public void stringAsMoveCustomMoves() {
        MatcherAssert.assertThat(
            new StringAsMove(new SmartMoves(Moves.SCISSORS), "r").toString(),
            Matchers.equalTo("Scissors")
        );
    }

    @Test
    public void exceptionMessages() {
        MatcherAssert.assertThat(
            new InvalidMoveCodeException(9).getMessage(),
            Matchers.equalTo(
                "invalid move code (9). The code must be something between 0 or 2"
            )
        );
        MatcherAssert.assertThat(
            new InvalidMoveException(),
            Matchers.instanceOf(IllegalArgumentException.class)
        );
        MatcherAssert.assertThat(
            new InvalidMovesException(),
            Matchers.instanceOf(IllegalArgumentException.class)
        );
    }
}

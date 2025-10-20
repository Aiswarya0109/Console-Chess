package input;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PositionTest {

    @Test
    void testConstructorAndGetters() {
        Position p = new Position(0, 0);
        assertEquals(0, p.getRow());
        assertEquals(0, p.getCol());

        Position q = new Position(7, 7);
        assertEquals(7, q.getRow());
        assertEquals(7, q.getCol());
    }

    @Test
    void testEqualsHashcodeAndToString() {
        Position a = new Position(3, 4);
        Position b = new Position(3, 4);
        Position c = new Position(4, 3);
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
        assertNotEquals(a, c);
        assertEquals("e5", a.toString()); // col 4 -> 'e', row 3 -> 8-3=5
    }

    @Test
    void testFromAlgebraic() {
        Position p = Position.fromAlgebraic("a8");
        assertEquals(new Position(0,0), p);

        Position q = Position.fromAlgebraic("e1");
        assertEquals(new Position(7,4), q);
    }

    @Test
    void testInvalidPositionThrows() {
        assertThrows(IllegalArgumentException.class, () -> new Position(-1, 0));
        assertThrows(IllegalArgumentException.class, () -> Position.fromAlgebraic("zzz"));
    }
}

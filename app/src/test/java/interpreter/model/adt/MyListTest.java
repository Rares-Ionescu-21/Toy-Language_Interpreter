package interpreter.model.adt;

import interpreter.exceptions.ADTException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MyListTest {
    private IList<String> list;

    @BeforeEach
    void setup() {
        list = new MyList<>();
    }

    @Test
    void addGetAndSizeWork() throws ADTException {
        list.add("first");
        list.add("second");
        assertEquals(2, list.size());
        assertEquals("first", list.get(0));
        assertEquals("second", list.get(1));
    }

    @Test
    void outOfBoundsThrows() {
        assertThrows(ADTException.class, () -> list.get(0));
    }
}

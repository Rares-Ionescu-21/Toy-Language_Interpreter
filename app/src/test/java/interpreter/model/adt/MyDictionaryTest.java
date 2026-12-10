package interpreter.model.adt;

import interpreter.exceptions.ADTException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MyDictionaryTest {
    private IDictionary<String, Integer> dict;

    @BeforeEach
    void setup() {
        dict = new MyDictionary<>();
    }

    @Test
    void putLookupUpdateAndRemoveWork() throws ADTException {
        dict.put("a", 10);
        assertTrue(dict.isDefined("a"));
        assertEquals(10, dict.lookup("a"));

        dict.update("a", 20);
        assertEquals(20, dict.lookup("a"));

        dict.remove("a");
        assertFalse(dict.isDefined("a"));
    }

    @Test
    void copyCreatesIndependentDictionary() throws ADTException {
        dict.put("x", 1);
        IDictionary<String, Integer> copy = dict.copy();
        copy.update("x", 99);
        copy.put("y", 2);

        assertEquals(1, dict.lookup("x"));
        assertFalse(dict.isDefined("y"));
        assertEquals(99, copy.lookup("x"));
        assertEquals(2, copy.lookup("y"));
    }

    @Test
    void lookupMissingKeyThrows() {
        assertThrows(ADTException.class, () -> dict.lookup("missing"));
    }
}

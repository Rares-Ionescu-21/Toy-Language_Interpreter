package interpreter.model.adt;

import interpreter.exceptions.ADTException;
import interpreter.model.value.IntValue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MyHeapTest {
    private IHeap heap;

    @BeforeEach
    void setup() {
        heap = new MyHeap();
    }

    @Test
    void allocateReturnsSequentialAddresses() throws ADTException {
        int a1 = heap.allocate(new IntValue(10));
        int a2 = heap.allocate(new IntValue(20));
        assertEquals(1, a1);
        assertEquals(2, a2);
        assertEquals(new IntValue(10), heap.get(1));
        assertEquals(new IntValue(20), heap.get(2));
    }

    @Test
    void missingAddressThrows() {
        assertThrows(ADTException.class, () -> heap.get(99));
        assertThrows(ADTException.class, () -> heap.update(99, new IntValue(1)));
    }
}

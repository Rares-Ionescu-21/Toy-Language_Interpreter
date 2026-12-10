package interpreter.model;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.stmt.NopStmt;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PrgStateTest {
    @Test
    void idsAreDistinct() {
        PrgState s1 = PrgState.of(new NopStmt());
        PrgState s2 = PrgState.of(new NopStmt());
        assertNotEquals(s1.getId(), s2.getId());
    }

    @Test
    void isNotCompletedAndOneStepOnEmptyStackThrows() throws MyException {
        PrgState state = PrgState.of(new NopStmt());
        assertTrue(state.isNotCompleted());
        assertTrue(state.oneStep().isEmpty());
        assertFalse(state.isNotCompleted());
        assertThrows(StatementException.class, state::oneStep);
    }
}

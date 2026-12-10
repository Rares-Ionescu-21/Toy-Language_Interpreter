package interpreter.controller;

import interpreter.model.PrgState;
import interpreter.model.adt.IHeap;
import interpreter.model.adt.IList;
import interpreter.model.stmt.IStmt;
import interpreter.model.stmt.NopStmt;
import interpreter.model.value.IntValue;
import interpreter.model.value.IValue;
import interpreter.repository.Repository;
import interpreter.view.Examples;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class ControllerTest {
    @TempDir
    Path dir;

    private PrgState run(IStmt program) throws Exception {
        PrgState state = PrgState.of(program);
        var repo = new Repository(state, dir.resolve("log.txt").toString());
        new Controller(repo, false).allStep();
        return state;
    }

    @Test
    void example2PrintsEighteen() throws Exception {
        PrgState state = run(Examples.EX2);
        assertEquals(new IntValue(18), state.getOut().get(0));
    }

    @Test
    void example4ReadsFileAndClosesIt() throws Exception {
        Path in = dir.resolve("test.in");
        Files.writeString(in, "15\n50\n");
        PrgState state = run(Examples.fileExample(in.toString()));
        assertEquals(List.of(new IntValue(15), new IntValue(50)), state.getOut().toList());
        assertTrue(state.getFileTable().toMap().isEmpty());
    }

    @Test
    void example9KeepsHeapLocationReachableThroughHeap() throws Exception {
        PrgState state = run(Examples.EX9);
        assertEquals(List.of(new IntValue(20)), state.getOut().toList());
    }

    @Test
    void example10WhileLoopPrintsCountdown() throws Exception {
        PrgState state = run(Examples.EX10);
        assertEquals(
                List.of(new IntValue(4), new IntValue(3), new IntValue(2), new IntValue(1), new IntValue(0)),
                state.getOut().toList()
        );
    }

    @Test
    void example11ConcurrentForkProducesExpectedHeapAndOutput() throws Exception {
        PrgState mainState = run(Examples.EX11);
        IHeap heap = mainState.getHeap();
        IList<IValue> out = mainState.getOut();

        // Main thread keeps v = 10
        assertEquals(new IntValue(10), mainState.getSymTable().lookup("v"));
        // Heap address 1 updated to 30
        assertEquals(new IntValue(30), heap.get(1));
        // Output has 4 values: main prints (10, 22 or 30) and child prints (32, 30)
        assertEquals(4, out.size());
        assertTrue(out.toList().contains(new IntValue(10)));
        assertTrue(out.toList().contains(new IntValue(32)));
        assertTrue(out.toList().contains(new IntValue(30)));
    }

    @Test
    void removeCompletedPrgFiltersFinishedThreads() throws Exception {
        PrgState finished = PrgState.of(new NopStmt());
        finished.oneStep();
        PrgState running = PrgState.of(new NopStmt());

        var repo = new Repository(running, dir.resolve("log.txt").toString());
        Controller controller = new Controller(repo, false);

        List<PrgState> active = controller.removeCompletedPrg(List.of(finished, running));
        assertEquals(1, active.size());
        assertSame(running, active.getFirst());
    }

    @Test
    void logFileStartsWithThreadId() throws Exception {
        run(Examples.EX1);
        String log = Files.readString(dir.resolve("log.txt"));
        assertTrue(log.contains("Id: "));
        assertTrue(log.indexOf("Id: ") < log.indexOf("ExeStack:"));
    }
}

package interpreter.controller;

import interpreter.model.PrgState;
import interpreter.model.adt.IHeap;
import interpreter.model.adt.IList;
import interpreter.model.stmt.NopStmt;
import interpreter.model.type.IntType;
import interpreter.model.value.IntValue;
import interpreter.model.value.IValue;
import interpreter.model.value.RefValue;
import interpreter.repository.Repository;
import interpreter.view.Examples;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class ConcurrentSchedulerAndGCTest {
    @TempDir
    Path dir;

    @Test
    void removeCompletedPrgKeepsOnlyNotCompletedStates() throws Exception {
        PrgState completed = PrgState.of(new NopStmt());
        completed.oneStep(); // now exeStack is empty

        PrgState active = PrgState.of(new NopStmt());
        var repo = new Repository(active, dir.resolve("log.txt").toString());
        Controller controller = new Controller(repo, false);

        List<PrgState> filtered = controller.removeCompletedPrg(List.of(completed, active));
        assertEquals(1, filtered.size());
        assertSame(active, filtered.getFirst());
    }

    @Test
    void garbageCollectorKeepsLocationReachableOnlyFromChildSymTable() {
        List<IValue> mainSymTableVals = List.of(new IntValue(10));
        List<IValue> childSymTableVals = List.of(new RefValue(1, new IntType()));

        Set<Integer> roots = GarbageCollector.getAddrFromSymTable(
                List.of(mainSymTableVals, childSymTableVals).stream()
                        .flatMap(List::stream)
                        .toList()
        );

        Map<Integer, IValue> heap = Map.of(
                1, new IntValue(30),
                2, new IntValue(99) // unreachable from any thread
        );

        Map<Integer, IValue> kept = GarbageCollector.safeGarbageCollector(roots, heap);
        assertEquals(Map.of(1, new IntValue(30)), kept);
    }

    @Test
    void ex11RunsConcurrentForkAndProducesExpectedResult() throws Exception {
        PrgState mainState = PrgState.of(Examples.EX11);
        Path logFile = dir.resolve("log11.txt");
        var repo = new Repository(mainState, logFile.toString());
        new Controller(repo, false).allStep();

        IHeap heap = mainState.getHeap();
        IList<IValue> out = mainState.getOut();

        assertEquals(new IntValue(10), mainState.getSymTable().lookup("v"));
        assertEquals(new IntValue(30), heap.get(1));
        assertEquals(4, out.size());
        assertTrue(out.toList().containsAll(List.of(
                new IntValue(10),
                new IntValue(32),
                new IntValue(30)
        )));

        String logContent = Files.readString(logFile);
        assertTrue(logContent.contains("Id: "));
    }
}

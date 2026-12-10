package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.exp.ReadHeapExp;
import interpreter.model.exp.ValueExp;
import interpreter.model.exp.VarExp;
import interpreter.model.type.IntType;
import interpreter.model.type.RefType;
import interpreter.model.value.IntValue;
import interpreter.model.value.RefValue;
import interpreter.model.value.StringValue;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Files;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;

class FileAndHeapStmtTest {
    @TempDir
    Path dir;

    @Test
    void fileOperationsReadAndCloseProperly() throws Exception {
        Path f = dir.resolve("numbers.in");
        Files.writeString(f, "7\n");
        ValueExp fileExp = new ValueExp(new StringValue(f.toString()));

        PrgState state = PrgState.of(new NopStmt());
        new VarDeclStmt("x", new IntType()).execute(state);
        new OpenRFileStmt(fileExp).execute(state);
        assertThrows(StatementException.class, () -> new OpenRFileStmt(fileExp).execute(state));

        new ReadFileStmt(fileExp, "x").execute(state);
        assertEquals(new IntValue(7), state.getSymTable().lookup("x"));

        new ReadFileStmt(fileExp, "x").execute(state);
        assertEquals(new IntValue(0), state.getSymTable().lookup("x"));

        new CloseRFileStmt(fileExp).execute(state);
        assertTrue(state.getFileTable().toMap().isEmpty());
    }

    @Test
    void heapOperationsAllocateReadAndWrite() throws MyException {
        PrgState state = PrgState.of(new NopStmt());
        new VarDeclStmt("v", new RefType(new IntType())).execute(state);
        new NewStmt("v", new ValueExp(new IntValue(20))).execute(state);

        assertEquals(new RefValue(1, new IntType()), state.getSymTable().lookup("v"));
        assertEquals(new IntValue(20), new ReadHeapExp(new VarExp("v")).eval(state.getSymTable(), state.getHeap()));

        new WriteHeapStmt("v", new ValueExp(new IntValue(30))).execute(state);
        assertEquals(new IntValue(30), state.getHeap().get(1));
    }
}

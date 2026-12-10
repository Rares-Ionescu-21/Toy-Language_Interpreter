package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.model.PrgState;
import interpreter.model.exp.ArithExp;
import interpreter.model.exp.ArithOp;
import interpreter.model.exp.LogicExp;
import interpreter.model.exp.LogicOp;
import interpreter.model.exp.RelExp;
import interpreter.model.exp.RelOp;
import interpreter.model.exp.ValueExp;
import interpreter.model.exp.VarExp;
import interpreter.model.type.BoolType;
import interpreter.model.type.IntType;
import interpreter.model.type.RefType;
import interpreter.model.type.StringType;
import interpreter.model.value.BoolValue;
import interpreter.model.value.IntValue;
import interpreter.model.value.StringValue;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class ForkStmtTest {
    @TempDir
    Path dir;

    @Test
    void forkCreatesAChildWithACopyOfTheSymTableAndTheSharedStructures() throws MyException {
        PrgState parent = PrgState.of(new NopStmt());
        new VarDeclStmt("v", new IntType()).execute(parent);

        var body = new AssignStmt("v", new ValueExp(new IntValue(32)));
        PrgState child = new ForkStmt(body).execute(parent).orElseThrow();

        assertNotEquals(parent.getId(), child.getId());
        assertSame(parent.getHeap(), child.getHeap());          // shared
        assertSame(parent.getOut(), child.getOut());            // shared
        assertSame(parent.getFileTable(), child.getFileTable()); // shared
        assertNotSame(parent.getSymTable(), child.getSymTable()); // a copy

        child.oneStep(); // v = 32 in the child
        assertEquals(new IntValue(32), child.getSymTable().lookup("v"));
        assertEquals(new IntValue(0), parent.getSymTable().lookup("v"));
    }

    @Test
    void nonForkStatementsReturnEmptyOptional() throws Exception {
        PrgState state = PrgState.of(new NopStmt());

        assertTrue(new VarDeclStmt("n", new IntType()).execute(state).isEmpty());
        assertTrue(new VarDeclStmt("b", new BoolType()).execute(state).isEmpty());
        assertTrue(new VarDeclStmt("s", new StringType()).execute(state).isEmpty());
        assertTrue(new VarDeclStmt("r", new RefType(new IntType())).execute(state).isEmpty());

        assertTrue(new AssignStmt("n", new ValueExp(new IntValue(5))).execute(state).isEmpty());
        assertTrue(new PrintStmt(new VarExp("n")).execute(state).isEmpty());
        assertTrue(new IfStmt(new LogicExp(LogicOp.AND, new ValueExp(new BoolValue(true)), new ValueExp(new BoolValue(true))),
                new NopStmt(), new NopStmt()).execute(state).isEmpty());
        assertTrue(new WhileStmt(new RelExp(RelOp.GT, new VarExp("n"), new ValueExp(new IntValue(10))),
                new NopStmt()).execute(state).isEmpty());
        assertTrue(new NewStmt("r", new ArithExp(ArithOp.ADD, new VarExp("n"), new ValueExp(new IntValue(1)))).execute(state).isEmpty());
        assertTrue(new WriteHeapStmt("r", new ValueExp(new IntValue(10))).execute(state).isEmpty());

        Path filePath = dir.resolve("sample.in");
        Files.writeString(filePath, "42\n");
        ValueExp fileNameExp = new ValueExp(new StringValue(filePath.toString()));
        assertTrue(new AssignStmt("s", fileNameExp).execute(state).isEmpty());
        assertTrue(new OpenRFileStmt(new VarExp("s")).execute(state).isEmpty());
        assertTrue(new ReadFileStmt(new VarExp("s"), "n").execute(state).isEmpty());
        assertTrue(new CloseRFileStmt(new VarExp("s")).execute(state).isEmpty());

        assertTrue(new CompStmt(new NopStmt(), new NopStmt()).execute(state).isEmpty());
        assertTrue(new NopStmt().execute(state).isEmpty());
    }
}

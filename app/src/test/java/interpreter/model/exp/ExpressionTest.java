package interpreter.model.exp;

import interpreter.exceptions.ExpressionException;
import interpreter.exceptions.MyException;
import interpreter.model.adt.*;
import interpreter.model.value.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ExpressionTest {
    private IDictionary<String, IValue> symTable;
    private IHeap heap;

    @BeforeEach
    void setup() {
        symTable = new MyDictionary<>();
        heap = new MyHeap();
    }

    @Test
    void arithmeticOperatorsAndPrecedenceWork() throws MyException {
        IExp exp = new ArithExp(ArithOp.ADD,
                new ValueExp(new IntValue(2)),
                new ArithExp(ArithOp.MUL, new ValueExp(new IntValue(3)), new ValueExp(new IntValue(5))));
        assertEquals(new IntValue(17), exp.eval(symTable, heap));
        assertEquals(new IntValue(4), new ArithExp(ArithOp.DIV, new ValueExp(new IntValue(8)), new ValueExp(new IntValue(2))).eval(symTable, heap));
        assertEquals(new IntValue(3), new ArithExp(ArithOp.SUB, new ValueExp(new IntValue(5)), new ValueExp(new IntValue(2))).eval(symTable, heap));
    }

    @Test
    void arithmeticErrorsThrow() {
        assertThrows(ExpressionException.class, () ->
                new ArithExp(ArithOp.DIV, new ValueExp(new IntValue(1)), new ValueExp(new IntValue(0))).eval(symTable, heap));
        assertThrows(ExpressionException.class, () ->
                new ArithExp(ArithOp.ADD, new ValueExp(new BoolValue(true)), new ValueExp(new IntValue(1))).eval(symTable, heap));
    }

    @Test
    void logicOperatorsWork() throws MyException {
        assertEquals(new BoolValue(false),
                new LogicExp(LogicOp.AND, new ValueExp(new BoolValue(true)), new ValueExp(new BoolValue(false))).eval(symTable, heap));
        assertEquals(new BoolValue(true),
                new LogicExp(LogicOp.OR, new ValueExp(new BoolValue(true)), new ValueExp(new BoolValue(false))).eval(symTable, heap));
        assertThrows(ExpressionException.class, () ->
                new LogicExp(LogicOp.AND, new ValueExp(new IntValue(1)), new ValueExp(new BoolValue(true))).eval(symTable, heap));
    }

    @Test
    void relationalOperatorsWork() throws MyException {
        IExp five = new ValueExp(new IntValue(5));
        IExp seven = new ValueExp(new IntValue(7));
        assertEquals(new BoolValue(true), new RelExp(RelOp.LT, five, seven).eval(symTable, heap));
        assertEquals(new BoolValue(false), new RelExp(RelOp.GT, five, seven).eval(symTable, heap));
        assertEquals(new BoolValue(true), new RelExp(RelOp.LE, five, five).eval(symTable, heap));
        assertEquals(new BoolValue(true), new RelExp(RelOp.GE, seven, five).eval(symTable, heap));
        assertEquals(new BoolValue(true), new RelExp(RelOp.EQ, five, five).eval(symTable, heap));
        assertEquals(new BoolValue(true), new RelExp(RelOp.NE, five, seven).eval(symTable, heap));
    }

    @Test
    void undefinedVariableThrows() {
        assertThrows(ExpressionException.class, () -> new VarExp("unknown").eval(symTable, heap));
    }
}

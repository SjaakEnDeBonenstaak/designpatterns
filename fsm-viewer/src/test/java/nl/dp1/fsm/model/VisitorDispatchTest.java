package nl.dp1.fsm.model;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class VisitorDispatchTest {

    // Tracks which visit() overload was called — keeps test assertions declarative.
    private static class TrackingVisitor implements IFsmVisitor {
        final List<String> visited = new ArrayList<>();

        @Override public void visit(InitialState  s) { visited.add("InitialState");  }
        @Override public void visit(SimpleState   s) { visited.add("SimpleState");   }
        @Override public void visit(CompoundState s) { visited.add("CompoundState"); }
        @Override public void visit(FinalState    s) { visited.add("FinalState");    }
        @Override public void visit(Transition    t) { visited.add("Transition");    }
    }

    @Test
    void visitor_dispatchesToCorrectOverloadForEachStateType() {
        // Visitor pattern: accept() must double-dispatch to the right visit() overload.
        // An anti-pattern would be a single visit(State) with instanceof checks inside.
        TrackingVisitor visitor = new TrackingVisitor();

        new InitialState("i",  "").accept(visitor);
        new SimpleState("s",   "S").accept(visitor);
        new CompoundState("c", "C").accept(visitor);
        new FinalState("f",    "").accept(visitor);

        assertEquals(List.of("InitialState", "SimpleState", "CompoundState", "FinalState"),
                visitor.visited);
    }

    @Test
    void visitor_transitionDispatchesToTransitionOverload() {
        // Transition also implements IFsmElement, so it must dispatch to visit(Transition),
        // not to any state overload.
        TrackingVisitor visitor = new TrackingVisitor();

        SimpleState a = new SimpleState("a", "A");
        SimpleState b = new SimpleState("b", "B");
        new Transition("t1", a, b, null, "").accept(visitor);

        assertEquals(List.of("Transition"), visitor.visited);
    }
}

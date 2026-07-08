package nl.dp1.fsm.model;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AbstractFsmVisitorTest {

    // Concrete subclass that records which state IDs were visited via visitState().
    private static class RecordingVisitor extends AbstractFsmVisitor {
        final List<String> visited = new ArrayList<>();

        @Override
        protected void visitState(State s) {
            visited.add(s.getId());
        }
    }

    @Test
    void compoundState_recursivelyVisitsChildren() {
        CompoundState compound = new CompoundState("c", "C");
        SimpleState   child1   = new SimpleState("s1", "S1");
        SimpleState   child2   = new SimpleState("s2", "S2");
        compound.addChild(child1);
        compound.addChild(child2);

        RecordingVisitor v = new RecordingVisitor();
        compound.accept(v);

        // compound itself + both children, depth-first
        assertEquals(List.of("c", "s1", "s2"), v.visited);
    }

    @Test
    void nestedCompoundState_fullDepthFirstTraversal() {
        CompoundState outer = new CompoundState("outer", "Outer");
        CompoundState inner = new CompoundState("inner", "Inner");
        SimpleState   leaf  = new SimpleState("leaf", "Leaf");
        inner.addChild(leaf);
        outer.addChild(inner);

        RecordingVisitor v = new RecordingVisitor();
        outer.accept(v);

        assertEquals(List.of("outer", "inner", "leaf"), v.visited);
    }

    @Test
    void allLeafTypes_callVisitState() {
        RecordingVisitor v = new RecordingVisitor();
        new InitialState("i", "").accept(v);
        new SimpleState ("s", "S").accept(v);
        new FinalState  ("f", "").accept(v);

        assertEquals(List.of("i", "s", "f"), v.visited);
    }

    @Test
    void transition_defaultDoesNothing() {
        AbstractFsmVisitor v = new AbstractFsmVisitor() {};
        SimpleState a = new SimpleState("a", "A");
        SimpleState b = new SimpleState("b", "B");
        assertDoesNotThrow(() -> new Transition("t1", a, b, null, "").accept(v));
    }

    @Test
    void subclass_canOverrideSpecificType_withoutBreakingOthers() {
        // Only FinalState is overridden; all others fall through to visitState().
        List<String> finalIds = new ArrayList<>();
        List<String> otherIds = new ArrayList<>();

        AbstractFsmVisitor v = new AbstractFsmVisitor() {
            @Override
            public void visit(FinalState state) {
                finalIds.add(state.getId());
            }

            @Override
            protected void visitState(State state) {
                otherIds.add(state.getId());
            }
        };

        new InitialState("i", "").accept(v);
        new SimpleState ("s", "S").accept(v);
        new FinalState  ("f", "").accept(v);

        assertEquals(List.of("f"), finalIds);
        assertEquals(List.of("i", "s"), otherIds);
    }
}

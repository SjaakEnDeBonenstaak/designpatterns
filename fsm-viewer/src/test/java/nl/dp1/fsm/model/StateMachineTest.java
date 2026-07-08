package nl.dp1.fsm.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class StateMachineTest {
    private StateMachine fsm;
    private SimpleState  stateA;
    private SimpleState  stateB;
    private Transition   t1;

    @BeforeEach
    void setUp() {
        stateA = new SimpleState("a", "State A");
        stateB = new SimpleState("b", "State B");
        Trigger trigger = new Trigger("evt", "event");
        t1 = new Transition("t1", stateA, stateB, trigger, "");
        stateA.addOutgoingTransition(t1);
        fsm = new StateMachine("TestFSM", List.of(stateA, stateB), List.of(trigger));
    }

    @Test
    void getAllStatesReturnsBothStates() {
        assertEquals(2, fsm.getAllStates().size());
    }

    @Test
    void getAllTransitionsReturnsT1() {
        List<Transition> transitions = fsm.getAllTransitions();
        assertEquals(1, transitions.size());
        assertSame(t1, transitions.get(0));
    }

    @Test
    void isSelfTransitionFalseForDifferentStates() {
        assertFalse(t1.isSelfTransition());
    }

    @Test
    void selfTransitionDetected() {
        Transition self = new Transition("ts", stateA, stateA, null, "");
        assertTrue(self.isSelfTransition());
    }

    @Test
    void isAutomaticTrueWhenNoTrigger() {
        Transition auto = new Transition("ta", stateA, stateB, null, "");
        assertTrue(auto.isAutomatic());
        assertFalse(t1.isAutomatic());
    }

    @Test
    void getAllStatesIncludesNestedChildren() {
        CompoundState compound = new CompoundState("c", "Compound");
        SimpleState   child    = new SimpleState("child", "Child");
        compound.addChild(child);
        StateMachine nested = new StateMachine("Nested", List.of(compound), List.of());
        List<State> all = nested.getAllStates();
        assertEquals(2, all.size());
        assertTrue(all.contains(compound));
        assertTrue(all.contains(child));
    }

    @Test
    void compoundAddChildSetsParent() {
        CompoundState compound = new CompoundState("c", "Compound");
        SimpleState   child    = new SimpleState("ch", "Child");
        compound.addChild(child);
        assertSame(compound, child.getParent());
    }
}

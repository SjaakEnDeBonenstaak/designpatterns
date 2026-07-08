package nl.dp1.fsm.io;

import nl.dp1.fsm.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FsmBuilderTest {

    private FsmBuilder builder;

    @BeforeEach
    void setUp() {
        builder = new FsmBuilder();
    }

    @Test
    void builder_assemblesStateMachineWithStatesAndTransitions() {
        // Builder pattern: construction is separated from representation.
        // The anti-pattern would be a single constructor with 10+ parameters, or
        // building the StateMachine directly in the parser via field assignments.
        builder.setName("TrafficLight");
        builder.addState("initial", null,  "",      StateType.INITIAL);
        builder.addState("red",     null,  "Red",   StateType.SIMPLE);
        builder.addState("green",   null,  "Green", StateType.SIMPLE);
        builder.addState("final",   null,  "",      StateType.FINAL);
        builder.addTrigger("tick", "tick");
        builder.addTransition("t1", "initial", "red",   "tick", "");
        builder.addTransition("t2", "red",     "green", "tick", "");
        builder.addTransition("t3", "green",   "final", "tick", "");

        StateMachine fsm = builder.build();

        assertEquals("TrafficLight", fsm.getName());
        assertEquals(4, fsm.getAllStates().size());
        assertEquals(3, fsm.getAllTransitions().size());
    }

    @Test
    void builder_linksTransitionEffectDuringBuild() {
        // Effects are declared after transitions in the .fsm grammar, so FsmBuilder
        // defers their wiring until build(). This tests that deferred linkage works.
        builder.addState("a", null, "A", StateType.SIMPLE);
        builder.addState("b", null, "B", StateType.SIMPLE);
        builder.addTransition("t1", "a", "b", null, "");
        builder.addAction("t1", "log event", ActionType.TRANSITION);

        StateMachine fsm = builder.build();

        Transition t1 = fsm.getAllTransitions().get(0);
        assertNotNull(t1.getEffect(), "Effect must be linked after build()");
        assertEquals("log event", t1.getEffect().getDescription());
    }
}

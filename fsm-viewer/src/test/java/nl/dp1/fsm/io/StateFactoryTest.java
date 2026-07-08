package nl.dp1.fsm.io;

import nl.dp1.fsm.model.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class StateFactoryTest {

    @Test
    void stateFactory_createsCorrectConcreteTypePerStateType() {
        // Factory pattern: the factory must hide the constructor details behind a
        // single create() call. An anti-pattern would be a switch/instanceof in
        // every caller instead of a centralised factory.
        StateFactory factory = new StateFactory();

        assertInstanceOf(InitialState.class,  factory.create(StateType.INITIAL,  "i", ""));
        assertInstanceOf(SimpleState.class,   factory.create(StateType.SIMPLE,   "s", "S"));
        assertInstanceOf(CompoundState.class, factory.create(StateType.COMPOUND, "c", "C"));
        assertInstanceOf(FinalState.class,    factory.create(StateType.FINAL,    "f", ""));
    }

    @Test
    void fsmBuilder_delegatesToInjectedCustomFactory() {
        // Open/Closed principle: FsmBuilder accepts any IStateFactory via its
        // constructor so behaviour can be extended without modifying FsmBuilder.
        // Hardcoding "new StateFactory()" inside every caller would violate OCP.
        int[] callCount = {0};
        IStateFactory customFactory = (type, id, name) -> {
            callCount[0]++;
            return new SimpleState(id, name);
        };

        FsmBuilder builder = new FsmBuilder(customFactory);
        builder.addState("a", null, "A", StateType.SIMPLE);
        builder.addState("b", null, "B", StateType.SIMPLE);

        assertEquals(2, callCount[0], "Builder must delegate every addState() call to the injected factory");
    }
}

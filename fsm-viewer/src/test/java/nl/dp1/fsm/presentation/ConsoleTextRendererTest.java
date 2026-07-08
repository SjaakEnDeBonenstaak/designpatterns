package nl.dp1.fsm.presentation;

import nl.dp1.fsm.io.FsmParser;
import nl.dp1.fsm.io.TextFileFsmReader;
import nl.dp1.fsm.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ConsoleTextRendererTest {
    private ConsoleTextRenderer renderer;
    private FsmParser           parser;

    @BeforeEach
    void setUp() {
        renderer = new ConsoleTextRenderer();
        parser   = new FsmParser(new TextFileFsmReader());
    }

    private StateMachine load(String name) {
        URL url = getClass().getClassLoader().getResource(name);
        assertNotNull(url);
        try {
            return parser.parse(Path.of(url.toURI()).toString());
        } catch (URISyntaxException e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void renderFsm_containsStateMachineName() {
        StateMachine fsm = load("example_lamp.fsm");
        String output = renderer.render(fsm);
        assertTrue(output.contains("StateMachine:"));
    }

    @Test
    void renderFsm_containsAllStateTypes() {
        StateMachine fsm = load("example_lamp.fsm");
        String output = renderer.render(fsm);
        assertTrue(output.contains("[INITIAL]"));
        assertTrue(output.contains("[COMPOUND]"));
        assertTrue(output.contains("[SIMPLE]"));
        assertTrue(output.contains("[FINAL]"));
    }

    @Test
    void renderFsm_containsTransitions() {
        StateMachine fsm = load("example_lamp.fsm");
        String output = renderer.render(fsm);
        assertTrue(output.contains("Transitions:"));
        assertTrue(output.contains("t1:"));
        assertTrue(output.contains("t4:"));
    }

    @Test
    void renderFsm_entryActionShown() {
        StateMachine fsm = load("example_lamp.fsm");
        String output = renderer.render(fsm);
        assertTrue(output.contains("Entry: Turn lamp on"));
        assertTrue(output.contains("Exit: Turn lamp off"));
    }

    @Test
    void renderFsm_compoundChildrenIndented() {
        StateMachine fsm = load("example_lamp.fsm");
        String output = renderer.render(fsm);
        // [COMPOUND] should appear before [SIMPLE] children at deeper indent
        int compoundIdx = output.indexOf("[COMPOUND]");
        int simpleIdx   = output.indexOf("[SIMPLE]");
        assertTrue(compoundIdx < simpleIdx, "COMPOUND should appear before its SIMPLE children");
    }

    @Test
    void renderSingleState_onlyThatState() {
        StateMachine fsm = load("example_lamp.fsm");
        State on = fsm.getAllStates().stream()
                .filter(s -> s.getId().equals("on"))
                .findFirst().orElseThrow();
        String output = renderer.render(on);
        assertTrue(output.contains("[SIMPLE]"));
        assertTrue(output.contains("Lamp is on"));
        assertFalse(output.contains("StateMachine:"));
    }

    @Test
    void renderSingleTransition() {
        StateMachine fsm = load("example_lamp.fsm");
        Transition t1 = fsm.getAllTransitions().stream()
                .filter(t -> t.getId().equals("t1"))
                .findFirst().orElseThrow();
        String output = renderer.render(t1);
        assertTrue(output.contains("t1:"));
        assertTrue(output.contains("initial"));
        assertTrue(output.contains("off"));
    }

    @Test
    void renderCompoundWithSubstates() {
        StateMachine fsm = load("example_lamp.fsm");
        CompoundState powered = (CompoundState) fsm.getAllStates().stream()
                .filter(s -> s.getId().equals("powered"))
                .findFirst().orElseThrow();
        String output = renderer.render(powered);
        assertTrue(output.contains("[COMPOUND]"));
        assertTrue(output.contains("[SIMPLE]"));
        assertTrue(output.contains("Lamp is off"));
        assertTrue(output.contains("Lamp is on"));
    }

    @Test
    void renderFsm_userAccount_deepNestingVisible() {
        StateMachine fsm = load("example_user_account.fsm");
        String output = renderer.render(fsm);
        assertTrue(output.contains("Unverified"));
        assertTrue(output.contains("send confirmation mail"));
        assertTrue(output.contains("Transitions:"));
    }

    @Test
    void renderTransition_effectShown() {
        StateMachine fsm = load("example_lamp.fsm");
        Transition t2 = fsm.getAllTransitions().stream()
                .filter(t -> t.getId().equals("t2"))
                .findFirst().orElseThrow();
        String output = renderer.render(t2);
        assertTrue(output.contains("reset off timer"));
    }

    @Test
    void renderSmallFsmInCode() {
        SimpleState a = new SimpleState("a", "A");
        SimpleState b = new SimpleState("b", "B");
        Trigger     e = new Trigger("click", "click");
        Transition  t = new Transition("t1", a, b, e, "x > 0");
        a.addOutgoingTransition(t);
        StateMachine fsm = new StateMachine("Mini", List.of(a, b), List.of(e));

        String output = renderer.render(fsm);
        assertTrue(output.contains("Mini"));
        assertTrue(output.contains("[SIMPLE] A"));
        assertTrue(output.contains("[SIMPLE] B"));
        assertTrue(output.contains("x > 0"));
    }
}

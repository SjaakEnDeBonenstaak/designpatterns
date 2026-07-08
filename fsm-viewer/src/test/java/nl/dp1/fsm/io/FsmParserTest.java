package nl.dp1.fsm.io;

import nl.dp1.fsm.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FsmParserTest {
    private FsmParser parser;

    @BeforeEach
    void setUp() {
        parser = new FsmParser(new TextFileFsmReader());
    }

    private String resource(String name) {
        URL url = getClass().getClassLoader().getResource(name);
        assertNotNull(url, "Resource not found: " + name);
        try {
            return Path.of(url.toURI()).toString();
        } catch (URISyntaxException e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void parseLamp_stateCount() {
        StateMachine fsm = parser.parse(resource("example_lamp.fsm"));
        assertEquals(5, fsm.getAllStates().size());
    }

    @Test
    void parseLamp_topLevelStates() {
        StateMachine fsm = parser.parse(resource("example_lamp.fsm"));
        // initial, powered (compound), final are top-level; off and on are children of powered
        long topLevel = fsm.getTopLevelStates().size();
        assertEquals(3, topLevel);
    }

    @Test
    void parseLamp_compoundHasTwoChildren() {
        StateMachine fsm = parser.parse(resource("example_lamp.fsm"));
        State powered = fsm.getAllStates().stream()
                .filter(s -> s.getId().equals("powered"))
                .findFirst().orElseThrow();
        assertInstanceOf(CompoundState.class, powered);
        assertEquals(2, ((CompoundState) powered).getChildren().size());
    }

    @Test
    void parseLamp_transitionCount() {
        StateMachine fsm = parser.parse(resource("example_lamp.fsm"));
        assertEquals(4, fsm.getAllTransitions().size());
    }

    @Test
    void parseLamp_selfTransitionDetection() {
        StateMachine fsm = parser.parse(resource("example_lamp.fsm"));
        boolean anyAuto = fsm.getAllTransitions().stream().anyMatch(Transition::isSelfTransition);
        assertFalse(anyAuto);
    }

    @Test
    void parseLamp_transitionEffectLinked() {
        StateMachine fsm = parser.parse(resource("example_lamp.fsm"));
        Transition t2 = fsm.getAllTransitions().stream()
                .filter(t -> t.getId().equals("t2"))
                .findFirst().orElseThrow();
        assertNotNull(t2.getEffect());
        assertEquals("reset off timer", t2.getEffect().getDescription());
    }

    @Test
    void parseLamp_entryExitActionsLinked() {
        StateMachine fsm = parser.parse(resource("example_lamp.fsm"));
        State on = fsm.getAllStates().stream()
                .filter(s -> s.getId().equals("on"))
                .findFirst().orElseThrow();
        assertEquals(1, on.getEntryActions().size());
        assertEquals("Turn lamp on", on.getEntryActions().get(0).getDescription());
        assertEquals(1, on.getExitActions().size());
        assertEquals("Turn lamp off", on.getExitActions().get(0).getDescription());
    }

    @Test
    void parseUserAccount_multipleEntryActions() {
        StateMachine fsm = parser.parse(resource("example_user_account.fsm"));
        State unverified = fsm.getAllStates().stream()
                .filter(s -> s.getId().equals("unverified"))
                .findFirst().orElseThrow();
        assertEquals(2, unverified.getEntryActions().size());
        assertEquals(1, unverified.getExitActions().size());
    }

    @Test
    void parseUserAccount_deepNesting() {
        StateMachine fsm = parser.parse(resource("example_user_account.fsm"));
        // unverified is inside inactive inside created
        State unverified = fsm.getAllStates().stream()
                .filter(s -> s.getId().equals("unverified"))
                .findFirst().orElseThrow();
        assertNotNull(unverified.getParent());
        assertEquals("inactive", unverified.getParent().getId());
        assertEquals("created", unverified.getParent().getParent().getId());
    }

    @Test
    void parseTransitionWithoutGuardQuotes() {
        // invalid_deterministic3 has: TRANSITION t1 state1 -> state2 mouse_click; (no guard)
        StateMachine fsm = parser.parse(resource("invalid_deterministic3.fsm"));
        Transition t1 = fsm.getAllTransitions().stream()
                .filter(t -> t.getId().equals("t1"))
                .findFirst().orElseThrow();
        assertNotNull(t1.getTrigger());
        assertEquals("mouse click", t1.getTrigger().getDescription());
        assertFalse(t1.hasGuard());
    }

    @Test
    void parseTransitionWithoutTrigger() {
        // user_account: TRANSITION t7 verified -> blocked "attempts >= 3";
        StateMachine fsm = parser.parse(resource("example_user_account.fsm"));
        Transition t7 = fsm.getAllTransitions().stream()
                .filter(t -> t.getId().equals("t7"))
                .findFirst().orElseThrow();
        assertTrue(t7.isAutomatic());
        assertTrue(t7.hasGuard());
        assertEquals("attempts >= 3", t7.getGuard());
    }

    @Test
    void tokenizer_handlesQuotedStringsWithSpaces() {
        List<String> tokens = parser.tokenize("ACTION state1 \"turn it on\" : ENTRY_ACTION");
        assertEquals(List.of("ACTION", "state1", "\"turn it on\"", ":", "ENTRY_ACTION"), tokens);
    }

    @Test
    void unknownKeywordThrowsParseException() {
        TextFileFsmReader reader = new TextFileFsmReader();
        List<String> defs = reader.readDefinitionsFromString("UNKNOWN foo;");
        FsmParser p = new FsmParser(path -> defs);
        assertThrows(ParseException.class, () -> p.parse("dummy"));
    }

    @Test
    void commentIsStripped() {
        TextFileFsmReader reader = new TextFileFsmReader();
        List<String> defs = reader.readDefinitionsFromString("# full comment\nSTATE s1 _ \"S1\" : SIMPLE;");
        assertEquals(1, defs.size());
        assertTrue(defs.get(0).startsWith("STATE"));
    }
}

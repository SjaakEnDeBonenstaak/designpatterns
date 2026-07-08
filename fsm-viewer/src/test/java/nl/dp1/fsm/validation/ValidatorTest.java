package nl.dp1.fsm.validation;

import nl.dp1.fsm.io.FsmParser;
import nl.dp1.fsm.io.TextFileFsmReader;
import nl.dp1.fsm.model.StateMachine;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ValidatorTest {
    private FsmParser         parser;
    private DeterminismValidator    det;
    private FinalStateValidator     fin;
    private CompoundTargetValidator cmp;

    @BeforeEach
    void setUp() {
        parser = new FsmParser(new TextFileFsmReader());
        det = new DeterminismValidator();
        fin = new FinalStateValidator();
        cmp = new CompoundTargetValidator();
    }

    private StateMachine load(String name) {
        URL url = getClass().getClassLoader().getResource(name);
        assertNotNull(url, "Resource not found: " + name);
        try {
            return parser.parse(Path.of(url.toURI()).toString());
        } catch (URISyntaxException e) {
            throw new RuntimeException(e);
        }
    }

    // ── DeterminismValidator ─────────────────────────────────────────────

    @Test
    void determinism_invalid1_duplicateTrigger() {
        StateMachine fsm = load("invalid_deterministic1.fsm");
        List<ValidationError> errors = det.validate(fsm);
        assertFalse(errors.isEmpty(), "Expected determinism error");
    }

    @Test
    void determinism_invalid2_duplicateGuard() {
        StateMachine fsm = load("invalid_deterministic2.fsm");
        List<ValidationError> errors = det.validate(fsm);
        assertFalse(errors.isEmpty(), "Expected determinism error");
    }

    @Test
    void determinism_invalid3_automaticWithOthers() {
        StateMachine fsm = load("invalid_deterministic3.fsm");
        List<ValidationError> errors = det.validate(fsm);
        assertFalse(errors.isEmpty(), "Expected determinism error (automatic + other transitions)");
    }

    @Test
    void determinism_validFile_noErrors() {
        StateMachine fsm = load("valid_deterministic.fsm");
        assertTrue(det.validate(fsm).isEmpty(), "Expected no determinism errors");
    }

    @Test
    void determinism_lampExample_noErrors() {
        StateMachine fsm = load("example_lamp.fsm");
        assertTrue(det.validate(fsm).isEmpty());
    }

    // ── FinalStateValidator ──────────────────────────────────────────────

    @Test
    void finalState_invalidFile_detected() {
        StateMachine fsm = load("invalid_final.fsm");
        List<ValidationError> errors = fin.validate(fsm);
        assertFalse(errors.isEmpty(), "Expected final-state error");
        assertTrue(errors.stream().anyMatch(e -> e.getElementId() != null && e.getElementId().equals("final")));
    }

    @Test
    void finalState_lampExample_noErrors() {
        StateMachine fsm = load("example_lamp.fsm");
        assertTrue(fin.validate(fsm).isEmpty());
    }

    @Test
    void finalState_validCompound_noErrors() {
        StateMachine fsm = load("valid_compound.fsm");
        assertTrue(fin.validate(fsm).isEmpty());
    }

    // ── CompoundTargetValidator ──────────────────────────────────────────

    @Test
    void compoundTarget_invalidFile_detected() {
        StateMachine fsm = load("invalid_compound.fsm");
        List<ValidationError> errors = cmp.validate(fsm);
        assertFalse(errors.isEmpty(), "Expected compound-target error");
    }

    @Test
    void compoundTarget_validCompoundFile_noErrors() {
        StateMachine fsm = load("valid_compound.fsm");
        assertTrue(cmp.validate(fsm).isEmpty(), "Transitions to simple states inside compound should be valid");
    }

    @Test
    void compoundTarget_userAccount_noErrors() {
        StateMachine fsm = load("example_user_account.fsm");
        assertTrue(cmp.validate(fsm).isEmpty());
    }

    // ── FsmValidator (context combining all strategies) ──────────────────

    @Test
    void fsmValidator_combinesErrors() {
        FsmValidator validator = new FsmValidator(List.of(det, fin, cmp));
        StateMachine fsm = load("invalid_compound.fsm");
        List<ValidationError> errors = validator.validateAll(fsm);
        assertFalse(errors.isEmpty());
    }

    @Test
    void fsmValidator_lampHasNoErrors() {
        FsmValidator validator = new FsmValidator(List.of(det, fin, cmp));
        StateMachine fsm = load("example_lamp.fsm");
        assertTrue(validator.validateAll(fsm).isEmpty());
    }

    @Test
    void fsmValidator_userAccountHasNoErrors() {
        FsmValidator validator = new FsmValidator(List.of(det, fin, cmp));
        StateMachine fsm = load("example_user_account.fsm");
        assertTrue(validator.validateAll(fsm).isEmpty());
    }
}

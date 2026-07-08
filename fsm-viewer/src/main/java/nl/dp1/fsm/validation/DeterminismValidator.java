package nl.dp1.fsm.validation;

import nl.dp1.fsm.model.*;

import java.util.*;

public class DeterminismValidator extends AbstractFsmVisitor implements IValidator {

    private List<ValidationError> errors;

    @Override
    public List<ValidationError> validate(StateMachine fsm) {
        errors = new ArrayList<>();
        fsm.getTopLevelStates().forEach(s -> s.accept(this));
        return errors;
    }

    @Override
    protected void visitState(State state) {
        List<Transition> outgoing = state.getOutgoingTransitions();
        if (outgoing.size() <= 1) return;

        boolean hasUnconditionalAutomatic = outgoing.stream()
                .anyMatch(t -> t.isAutomatic() && !t.hasGuard());
        if (hasUnconditionalAutomatic) {
            errors.add(new ValidationError(
                "State has an unconditional automatic transition alongside other transitions — the others are unreachable",
                state.getId()
            ));
            return;
        }

        Map<String, List<Transition>> byTrigger = new LinkedHashMap<>();
        for (Transition t : outgoing) {
            String key = t.isAutomatic() ? null : t.getTrigger().getId();
            byTrigger.computeIfAbsent(key, k -> new ArrayList<>()).add(t);
        }

        for (Map.Entry<String, List<Transition>> entry : byTrigger.entrySet()) {
            List<Transition> group = entry.getValue();
            if (group.size() <= 1) continue;

            Set<String> guards = new HashSet<>();
            for (Transition t : group) {
                if (!t.hasGuard()) {
                    errors.add(new ValidationError(
                        "State has multiple transitions for trigger '" + entry.getKey() +
                        "' but transition '" + t.getId() + "' has no guard",
                        state.getId()
                    ));
                    break;
                }
                if (!guards.add(t.getGuard())) {
                    errors.add(new ValidationError(
                        "State has duplicate guard '" + t.getGuard() +
                        "' for trigger '" + entry.getKey() + "'",
                        state.getId()
                    ));
                    break;
                }
            }
        }
    }
}

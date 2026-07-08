package nl.dp1.fsm.validation;

import nl.dp1.fsm.model.*;

import java.util.ArrayList;
import java.util.List;

public class FinalStateValidator extends AbstractFsmVisitor implements IValidator {

    private List<ValidationError> errors;

    @Override
    public List<ValidationError> validate(StateMachine fsm) {
        errors = new ArrayList<>();
        fsm.getTopLevelStates().forEach(s -> s.accept(this));
        return errors;
    }

    @Override
    public void visit(FinalState state) {
        if (!state.getOutgoingTransitions().isEmpty()) {
            errors.add(new ValidationError(
                "Final state has outgoing transitions, which is not allowed",
                state.getId()
            ));
        }
    }
}

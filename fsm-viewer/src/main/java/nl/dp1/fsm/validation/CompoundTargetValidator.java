package nl.dp1.fsm.validation;

import nl.dp1.fsm.model.*;

import java.util.ArrayList;
import java.util.List;

public class CompoundTargetValidator extends AbstractFsmVisitor implements IValidator {

    private List<ValidationError> errors;

    @Override
    public List<ValidationError> validate(StateMachine fsm) {
        errors = new ArrayList<>();
        fsm.getTopLevelStates().forEach(s -> s.accept(this));
        return errors;
    }

    @Override
    protected void visitState(State state) {
        state.getOutgoingTransitions().forEach(t -> t.accept(this));
    }

    @Override
    public void visit(Transition t) {
        if (t.getTarget() instanceof CompoundState) {
            errors.add(new ValidationError(
                "Transition ends at compound state '" + t.getTarget().getId() + "', which is not allowed",
                t.getId()
            ));
        }
    }
}

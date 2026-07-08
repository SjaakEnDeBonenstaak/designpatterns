package nl.dp1.fsm.validation;

import nl.dp1.fsm.model.StateMachine;

import java.util.ArrayList;
import java.util.List;

public class FsmValidator {
    private final List<IValidator> validators;

    public FsmValidator(List<IValidator> validators) {
        this.validators = List.copyOf(validators);
    }

    public List<ValidationError> validateAll(StateMachine fsm) {
        List<ValidationError> all = new ArrayList<>();
        for (IValidator v : validators) {
            all.addAll(v.validate(fsm));
        }
        return all;
    }
}

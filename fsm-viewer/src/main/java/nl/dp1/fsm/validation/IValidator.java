package nl.dp1.fsm.validation;

import nl.dp1.fsm.model.StateMachine;
import java.util.List;

public interface IValidator {
    List<ValidationError> validate(StateMachine fsm);
}

package nl.dp1.fsm.model;

public class Trigger {
    private final String id;
    private final String description;

    public Trigger(String id, String description) {
        this.id = id;
        this.description = description;
    }

    public String getId() { return id; }
    public String getDescription() { return description; }

    @Override
    public String toString() {
        return description;
    }
}

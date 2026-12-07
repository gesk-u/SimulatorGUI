package simu.model;

/**
 * What the screen needs to know about one patient: their number and why they came.
 * A small, unchangeable copy, so the UI thread never touches the engine's Customer objects.
 */
public record Patient(int id, VisitReason reason) {

    public static Patient of(Customer c) {
        return new Patient(c.getId(), c.getReason());
    }
}

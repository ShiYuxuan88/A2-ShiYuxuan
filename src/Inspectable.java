/** The inspection operations shared by attractions and unrelated facilities. */
public interface Inspectable {
    String getName();

    /** Closes this item for inspection, returning false if it is already closed. */
    boolean beginInspection();

    /** Records a result and reopens an item that was closed for inspection. */
    void finishInspection(InspectionOutcome outcome);

    boolean isOpen();

    /** Returns the last result, or null if no inspection has been completed. */
    InspectionOutcome getLastInspection();
}

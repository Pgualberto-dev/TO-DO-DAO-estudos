package model;

public enum TaskStatus {

    PENDING("Pending"),
    IN_PROGRESS("In Progress"),
    COMPLETED("Completed");

    private final String displayName;

    TaskStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static TaskStatus fromDisplayName(String displayName) {
        if (displayName == null) {
            throw new IllegalArgumentException("Unknown task status: " + displayName);
        }
        String trimmedDisplayName = displayName.trim();
        for (TaskStatus status : values()) {
            if (status.displayName.equalsIgnoreCase(trimmedDisplayName)) {
                return status;
            }
        }
        throw new IllegalArgumentException("Unknown task status: " + displayName);
    }
}

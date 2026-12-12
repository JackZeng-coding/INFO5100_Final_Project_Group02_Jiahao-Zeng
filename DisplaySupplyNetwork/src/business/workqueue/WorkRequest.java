package business.workqueue;

import business.role.Role;
import business.useraccount.UserAccount;
import java.time.LocalDate;
import java.util.ArrayList;

/**
 * @author jiahao zeng
 * Abstract parent of the 3 request types. It keeps what every request has
 * (ID, sender, status, dates, history) and the ONE method that changes the
 * status. Each subclass decides which status changes are allowed and which
 * role may make them.
 */
public abstract class WorkRequest {

    /**
     * All statuses used by the 3 request types:
     * Price Approval:  Pending -> Approved / Rejected
     * Shipment:        Pending -> Picking -> Shipped
     * Purchase Order:  Pending -> Accepted -> In Production -> Shipped -> Received
     */
    public enum Status {
        PENDING("Pending"),
        APPROVED("Approved"),
        REJECTED("Rejected"),
        PICKING("Picking"),
        ACCEPTED("Accepted"),
        IN_PRODUCTION("In Production"),
        SHIPPED("Shipped"),
        RECEIVED("Received");

        private final String displayName;

        Status(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }

        @Override
        public String toString() {
            return displayName;
        }
    }

    private static int counter = 1;

    private final String requestId;
    private final UserAccount sender;
    private UserAccount handledBy;          // who made the last status change (null while Pending)
    private Status status;
    private final String note;              // optional message from the sender
    private final LocalDate requestDate;
    private LocalDate lastUpdated;
    private final ArrayList<String> history; // one line per status change

    public WorkRequest(UserAccount sender, String note) {
        this.requestId = String.format("REQ%04d", counter++);
        this.sender = sender;
        this.note = note;
        this.status = Status.PENDING;
        this.requestDate = LocalDate.now();
        this.lastUpdated = requestDate;
        this.history = new ArrayList<>();
        history.add(requestDate + "  Created (" + status + ") by " + sender);
    }

    /** "Price Approval", "Shipment" or "Purchase Order". */
    public abstract String getRequestType();

    /** One line that describes this request, for tables. */
    public abstract String getDescription();

    /** True when the request has reached its last status. */
    public abstract boolean isCompleted();

    /**
     * The only place where the status changes. It works only if the request
     * is currently in status "from"; otherwise nothing changes and it returns
     * false (e.g. a Pending order cannot jump to Shipped).
     */
    protected boolean changeStatus(Status from, Status to, UserAccount by, String comment) {
        if (status != from || by == null) {
            return false;
        }
        status = to;
        handledBy = by;
        lastUpdated = LocalDate.now();
        String line = lastUpdated + "  " + from + " -> " + to + " by " + by;
        if (comment != null && !comment.trim().isEmpty()) {
            line = line + "  (" + comment.trim() + ")";
        }
        history.add(line);
        return true;
    }

    /** True if the account exists and has this role. Used by the subclasses. */
    protected boolean hasRole(UserAccount account, Role.RoleType roleType) {
        return account != null && account.getRole() != null
                && account.getRole().getRoleType() == roleType;
    }

    // ----- Getters -----
    public String getRequestId() {
        return requestId;
    }

    public UserAccount getSender() {
        return sender;
    }

    public UserAccount getHandledBy() {
        return handledBy;
    }

    public Status getStatus() {
        return status;
    }

    public String getNote() {
        return note;
    }

    public LocalDate getRequestDate() {
        return requestDate;
    }

    public LocalDate getLastUpdated() {
        return lastUpdated;
    }

    public ArrayList<String> getHistory() {
        return history;
    }

    /** The whole history as one text, one line per change (for a message dialog). */
    public String getHistoryText() {
        String text = "";
        for (String line : history) {
            text = text + line + "\n";
        }
        return text;
    }

    // Shown in column 0 of a JTable
    @Override
    public String toString() {
        return requestId;
    }
}

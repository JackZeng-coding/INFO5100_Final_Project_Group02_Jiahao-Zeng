package business.workqueue;

import java.util.ArrayList;

/**
 * @author jiahao zeng
 * A list of work requests. Each Organization has one (requests it must
 * handle), each UserAccount has one (requests it sent), and the Network has
 * one (purchase orders between enterprises).
 */
public class WorkQueue {

    private final ArrayList<WorkRequest> workRequestList;

    public WorkQueue() {
        workRequestList = new ArrayList<>();
    }

    public ArrayList<WorkRequest> getWorkRequestList() {
        return workRequestList;
    }

    /** Adds a request once. null or a request that is already here is ignored. */
    public void addWorkRequest(WorkRequest request) {
        if (request != null && !workRequestList.contains(request)) {
            workRequestList.add(request);
        }
    }

    public boolean removeWorkRequest(WorkRequest request) {
        return workRequestList.remove(request);
    }

    public WorkRequest findById(String requestId) {
        if (requestId == null) {
            return null;
        }
        for (WorkRequest request : workRequestList) {
            if (request.getRequestId().equalsIgnoreCase(requestId.trim())) {
                return request;
            }
        }
        return null;
    }

    /** How many requests in this queue have this status (used by reports). */
    public int countByStatus(WorkRequest.Status status) {
        int count = 0;
        for (WorkRequest request : workRequestList) {
            if (request.getStatus() == status) {
                count++;
            }
        }
        return count;
    }
}

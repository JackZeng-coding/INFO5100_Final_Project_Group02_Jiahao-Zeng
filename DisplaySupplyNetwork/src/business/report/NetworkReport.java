/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package business.report;

import business.enterprise.Enterprise;
import business.network.Network;
import business.organization.Organization;
import business.role.Role;
import business.useraccount.UserAccount;
import business.workqueue.PriceApprovalRequest;
import business.workqueue.PurchaseOrderRequest;
import business.workqueue.ShipmentRequest;
import business.workqueue.WorkRequest;
import java.util.ArrayList;

/**
 *
 * @author jiahao zeng
 * Reporting module: summary figures for one network, calculated from the
 * work requests of all its enterprises. The UI only displays these numbers;
 * all calculations are here, so the configuration tests can check them.
 */
public class NetworkReport {

    // Request types, as returned by WorkRequest.getRequestType()
    public static final String PRICE_APPROVAL = "Price Approval";
    public static final String SHIPMENT = "Shipment";
    public static final String PURCHASE_ORDER = "Purchase Order";

    private final Network network;
    private final ArrayList<WorkRequest> allRequests;

    public NetworkReport(Network network) {
        this.network = network;
        this.allRequests = collectRequests();
    }

    /**
     * Every request of the network exactly once: the queue of every
     * organization plus the network's own queue (purchase orders).
     */
    private ArrayList<WorkRequest> collectRequests() {
        ArrayList<WorkRequest> list = new ArrayList<>();
        if (network == null) {
            return list;
        }
        for (Enterprise enterprise : network.getEnterpriseDirectory().getEnterpriseList()) {
            for (Organization organization : enterprise.getOrganizationDirectory().getOrganizationList()) {
                for (WorkRequest request : organization.getWorkQueue().getWorkRequestList()) {
                    if (!list.contains(request)) {
                        list.add(request);
                    }
                }
            }
        }
        for (WorkRequest request : network.getWorkQueue().getWorkRequestList()) {
            if (!list.contains(request)) {
                list.add(request);
            }
        }
        return list;
    }

    // ----- Structure -----
    public int getEnterpriseCount() {
        if (network == null) {
            return 0;
        }
        return network.getEnterpriseDirectory().getEnterpriseList().size();
    }

    public int getOrganizationCount() {
        int count = 0;
        if (network == null) {
            return count;
        }
        for (Enterprise enterprise : network.getEnterpriseDirectory().getEnterpriseList()) {
            count += enterprise.getOrganizationDirectory().getOrganizationList().size();
        }
        return count;
    }

    /** Staff accounts in all organizations (enterprise admins not counted). */
    public int getEmployeeCount() {
        int count = 0;
        if (network == null) {
            return count;
        }
        for (Enterprise enterprise : network.getEnterpriseDirectory().getEnterpriseList()) {
            for (Organization organization : enterprise.getOrganizationDirectory().getOrganizationList()) {
                count += organization.getUserAccountDirectory().getUserAccountList().size();
            }
        }
        return count;
    }

    public int getProductCount() {
        if (network == null) {
            return 0;
        }
        return network.getAllProducts().size();
    }

    // ----- Work requests -----
    public int getRequestCount() {
        return allRequests.size();
    }

    public int countByType(String type) {
        int count = 0;
        for (WorkRequest request : allRequests) {
            if (request.getRequestType().equals(type)) {
                count++;
            }
        }
        return count;
    }

    public int countByTypeAndStatus(String type, WorkRequest.Status status) {
        int count = 0;
        for (WorkRequest request : allRequests) {
            if (request.getRequestType().equals(type) && request.getStatus() == status) {
                count++;
            }
        }
        return count;
    }

    /** Requests that reached their last status (each type decides this itself). */
    public int countCompleted() {
        int count = 0;
        for (WorkRequest request : allRequests) {
            if (request.isCompleted()) {
                count++;
            }
        }
        return count;
    }

    public int countOpen() {
        return getRequestCount() - countCompleted();
    }

    // ----- Sales (price approvals) -----
    /** Total value (quoted price x quantity) of all approved quotes. */
    public double getApprovedQuoteValue() {
        double total = 0;
        for (WorkRequest request : allRequests) {
            if (request instanceof PriceApprovalRequest && request.getStatus() == WorkRequest.Status.APPROVED) {
                total += ((PriceApprovalRequest) request).getTotalAmount();
            }
        }
        return total;
    }

    /** Estimated gross margin of approved quotes: (quoted price - factory price) x quantity. */
    public double getApprovedGrossMargin() {
        double total = 0;
        for (WorkRequest request : allRequests) {
            if (request instanceof PriceApprovalRequest && request.getStatus() == WorkRequest.Status.APPROVED) {
                PriceApprovalRequest quote = (PriceApprovalRequest) request;
                if (quote.getProduct() != null) {
                    total += (quote.getQuotedPrice() - quote.getProduct().getFactoryPrice()) * quote.getQuantity();
                }
            }
        }
        return total;
    }

    /** Average discount (in percent) of the approved quotes. */
    public double getAverageApprovedDiscount() {
        double sum = 0;
        int count = 0;
        for (WorkRequest request : allRequests) {
            if (request instanceof PriceApprovalRequest && request.getStatus() == WorkRequest.Status.APPROVED) {
                sum += ((PriceApprovalRequest) request).getDiscountPercent();
                count++;
            }
        }
        if (count == 0) {
            return 0;
        }
        return sum / count;
    }

    /** Approved quotes as a percent of all decided quotes (approved + rejected). */
    public double getApprovalRate() {
        int approved = countByTypeAndStatus(PRICE_APPROVAL, WorkRequest.Status.APPROVED);
        int rejected = countByTypeAndStatus(PRICE_APPROVAL, WorkRequest.Status.REJECTED);
        return percent(approved, approved + rejected);
    }

    // ----- Purchase orders -----
    /** Total value of purchase orders in this status, or of all orders if status is null. */
    public double getOrderValue(WorkRequest.Status status) {
        double total = 0;
        for (WorkRequest request : allRequests) {
            if (request instanceof PurchaseOrderRequest && (status == null || request.getStatus() == status)) {
                total += ((PurchaseOrderRequest) request).getTotalAmount();
            }
        }
        return total;
    }

    // ----- Shipments -----
    public double getShipmentCompletionRate() {
        return percent(countByTypeAndStatus(SHIPMENT, WorkRequest.Status.SHIPPED), countByType(SHIPMENT));
    }

    // ----- Per sales representative -----
    /** All Sales Representative accounts in the network. */
    public ArrayList<UserAccount> getSalesReps() {
        ArrayList<UserAccount> reps = new ArrayList<>();
        if (network == null) {
            return reps;
        }
        for (Enterprise enterprise : network.getEnterpriseDirectory().getEnterpriseList()) {
            for (Organization organization : enterprise.getOrganizationDirectory().getOrganizationList()) {
                for (UserAccount account : organization.getUserAccountDirectory().getUserAccountList()) {
                    if (account.getRole() != null
                            && account.getRole().getRoleType() == Role.RoleType.SALES_REPRESENTATIVE) {
                        reps.add(account);
                    }
                }
            }
        }
        return reps;
    }

    public int countQuotesBy(UserAccount rep) {
        int count = 0;
        for (WorkRequest request : allRequests) {
            if (request instanceof PriceApprovalRequest && request.getSender() == rep) {
                count++;
            }
        }
        return count;
    }

    public int countApprovedQuotesBy(UserAccount rep) {
        int count = 0;
        for (WorkRequest request : allRequests) {
            if (request instanceof PriceApprovalRequest && request.getSender() == rep
                    && request.getStatus() == WorkRequest.Status.APPROVED) {
                count++;
            }
        }
        return count;
    }

    public double getApprovedValueBy(UserAccount rep) {
        double total = 0;
        for (WorkRequest request : allRequests) {
            if (request instanceof PriceApprovalRequest && request.getSender() == rep
                    && request.getStatus() == WorkRequest.Status.APPROVED) {
                total += ((PriceApprovalRequest) request).getTotalAmount();
            }
        }
        return total;
    }

    public int countShipmentsBy(UserAccount rep) {
        int count = 0;
        for (WorkRequest request : allRequests) {
            if (request instanceof ShipmentRequest && request.getSender() == rep) {
                count++;
            }
        }
        return count;
    }

    /** part / whole in percent; 0 when whole is 0 (no division by zero). */
    private double percent(int part, int whole) {
        if (whole == 0) {
            return 0;
        }
        return part * 100.0 / whole;
    }
}
package business.workqueue;

import business.product.Product;
import business.role.Role;
import business.useraccount.UserAccount;

/**
 * @author jiahao zeng
 * Cross-organization: Sales asks Logistics (the warehouse) to ship goods to
 * a customer.
 * Pending -> Picking -> Shipped
 */
public class ShipmentRequest extends WorkRequest {

    private final String customerName;
    private final Product product;
    private final int quantity;
    private final String deliveryAddress;
    private String trackingNumber;

    public ShipmentRequest(UserAccount sender, String customerName, Product product,
            int quantity, String deliveryAddress, String note) {
        super(sender, note);
        this.customerName = customerName;
        this.product = product;
        this.quantity = quantity;
        this.deliveryAddress = deliveryAddress;
    }

    @Override
    public String getRequestType() {
        return "Shipment";
    }

    @Override
    public String getDescription() {
        String model = "-";
        if (product != null) {
            model = product.getModelNumber();
        }
        return String.format("%d x %s to %s, %s", quantity, model, customerName, deliveryAddress);
    }

    @Override
    public boolean isCompleted() {
        return getStatus() == Status.SHIPPED;
    }

    /** Warehouse Staff starts picking the goods: Pending -> Picking. */
    public boolean startPicking(UserAccount staff) {
        if (!hasRole(staff, Role.RoleType.WAREHOUSE_STAFF)) {
            return false;
        }
        return changeStatus(Status.PENDING, Status.PICKING, staff, null);
    }

    /** Warehouse Staff ships the goods with a tracking number: Picking -> Shipped. */
    public boolean ship(UserAccount staff, String trackingNumber) {
        if (!hasRole(staff, Role.RoleType.WAREHOUSE_STAFF)) {
            return false;
        }
        if (trackingNumber == null || trackingNumber.trim().isEmpty()) {
            return false;
        }
        if (!changeStatus(Status.PICKING, Status.SHIPPED, staff, "Tracking " + trackingNumber.trim())) {
            return false;
        }
        this.trackingNumber = trackingNumber.trim();
        return true;
    }

    // ----- Getters -----
    public String getCustomerName() {
        return customerName;
    }

    public Product getProduct() {
        return product;
    }

    public int getQuantity() {
        return quantity;
    }

    public String getDeliveryAddress() {
        return deliveryAddress;
    }

    public String getTrackingNumber() {
        return trackingNumber;
    }
}

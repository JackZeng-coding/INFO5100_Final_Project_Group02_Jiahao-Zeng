package business.workqueue;

import business.enterprise.Enterprise;
import business.enterprise.ManufacturerEnterprise;
import business.product.Product;
import business.role.Role;
import business.useraccount.UserAccount;

/**
 * @author jiahao zeng
 * Cross-enterprise: the US importer orders displays from the China
 * manufacturer. The Production Planner moves it through production, and the
 * importer's Warehouse Staff confirms that the goods arrived.
 * Pending -> Accepted -> In Production -> Shipped -> Received
 */
public class PurchaseOrderRequest extends WorkRequest {

    private final Enterprise buyer;                 // the importer that places the order
    private final ManufacturerEnterprise supplier;  // the manufacturer that makes the product
    private final Product product;
    private final int quantity;
    private final double unitPrice;                 // factory price when the order was placed

    public PurchaseOrderRequest(UserAccount sender, Enterprise buyer, Product product,
            int quantity, String note) {
        super(sender, note);
        this.buyer = buyer;
        this.product = product;
        this.quantity = quantity;
        if (product != null) {
            this.supplier = product.getManufacturer();
            this.unitPrice = product.getFactoryPrice();
        } else {
            this.supplier = null;
            this.unitPrice = 0;
        }
    }

    @Override
    public String getRequestType() {
        return "Purchase Order";
    }

    @Override
    public String getDescription() {
        String model = "-";
        if (product != null) {
            model = product.getModelNumber();
        }
        return String.format("%d x %s, $%,.2f", quantity, model, getTotalAmount());
    }

    @Override
    public boolean isCompleted() {
        return getStatus() == Status.RECEIVED;
    }

    public double getTotalAmount() {
        return unitPrice * quantity;
    }

    /** Production Planner accepts the order: Pending -> Accepted. */
    public boolean accept(UserAccount planner, String comment) {
        if (!hasRole(planner, Role.RoleType.PRODUCTION_PLANNER)) {
            return false;
        }
        return changeStatus(Status.PENDING, Status.ACCEPTED, planner, comment);
    }

    /** Production Planner starts production: Accepted -> In Production. */
    public boolean startProduction(UserAccount planner) {
        if (!hasRole(planner, Role.RoleType.PRODUCTION_PLANNER)) {
            return false;
        }
        return changeStatus(Status.ACCEPTED, Status.IN_PRODUCTION, planner, null);
    }

    /** Production Planner ships the finished displays: In Production -> Shipped. */
    public boolean ship(UserAccount planner, String comment) {
        if (!hasRole(planner, Role.RoleType.PRODUCTION_PLANNER)) {
            return false;
        }
        return changeStatus(Status.IN_PRODUCTION, Status.SHIPPED, planner, comment);
    }

    /** The importer's Warehouse Staff confirms the goods arrived: Shipped -> Received. */
    public boolean receive(UserAccount staff) {
        if (!hasRole(staff, Role.RoleType.WAREHOUSE_STAFF)) {
            return false;
        }
        return changeStatus(Status.SHIPPED, Status.RECEIVED, staff, null);
    }

    // ----- Getters -----
    public Enterprise getBuyer() {
        return buyer;
    }

    public ManufacturerEnterprise getSupplier() {
        return supplier;
    }

    public Product getProduct() {
        return product;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getUnitPrice() {
        return unitPrice;
    }
}

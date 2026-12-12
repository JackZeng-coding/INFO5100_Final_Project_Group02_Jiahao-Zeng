package business.workqueue;

import business.product.Product;
import business.role.Role;
import business.useraccount.UserAccount;

/**
 * @author jiahao zeng
 * Inside the Sales organization: a Sales Representative asks the Sales
 * Manager to approve a special price for a customer.
 * Pending -> Approved / Rejected
 */
public class PriceApprovalRequest extends WorkRequest {

    private final String customerName;
    private final Product product;
    private final int quantity;
    private final double listPrice;     // copied from the product when the request is made
    private final double quotedPrice;   // the special unit price the sales rep wants to offer
    private String managerComment;

    public PriceApprovalRequest(UserAccount sender, String customerName, Product product,
            int quantity, double quotedPrice, String note) {
        super(sender, note);
        this.customerName = customerName;
        this.product = product;
        this.quantity = quantity;
        this.quotedPrice = quotedPrice;
        if (product != null) {
            this.listPrice = product.getListPrice();
        } else {
            this.listPrice = 0;
        }
    }

    @Override
    public String getRequestType() {
        return "Price Approval";
    }

    @Override
    public String getDescription() {
        String model = "-";
        if (product != null) {
            model = product.getModelNumber();
        }
        return String.format("%s: %d x %s at $%,.2f (%.1f%% off)",
                customerName, quantity, model, quotedPrice, getDiscountPercent());
    }

    @Override
    public boolean isCompleted() {
        return getStatus() == Status.APPROVED || getStatus() == Status.REJECTED;
    }

    /** How far below the list price the quoted price is, in percent. */
    public double getDiscountPercent() {
        if (listPrice <= 0) {
            return 0;
        }
        return (listPrice - quotedPrice) / listPrice * 100;
    }

    /** True if the quoted price is lower than what the factory charges us (we would lose money). */
    public boolean isBelowFactoryPrice() {
        return product != null && quotedPrice < product.getFactoryPrice();
    }

    public double getTotalAmount() {
        return quotedPrice * quantity;
    }

    /** Only a Sales Manager can approve, and only while the request is Pending. */
    public boolean approve(UserAccount manager, String comment) {
        if (!hasRole(manager, Role.RoleType.SALES_MANAGER)) {
            return false;
        }
        if (!changeStatus(Status.PENDING, Status.APPROVED, manager, comment)) {
            return false;
        }
        managerComment = comment;
        return true;
    }

    /** Only a Sales Manager can reject, and only while the request is Pending. */
    public boolean reject(UserAccount manager, String comment) {
        if (!hasRole(manager, Role.RoleType.SALES_MANAGER)) {
            return false;
        }
        if (!changeStatus(Status.PENDING, Status.REJECTED, manager, comment)) {
            return false;
        }
        managerComment = comment;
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

    public double getListPrice() {
        return listPrice;
    }

    public double getQuotedPrice() {
        return quotedPrice;
    }

    public String getManagerComment() {
        return managerComment;
    }
}

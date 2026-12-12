/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package business;

import business.enterprise.Enterprise;
import business.network.Network;
import business.organization.Organization;
import business.product.Product;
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
 * Test cases for the configuration module: builds the system with
 * ConfigureASystem and checks that the model behaves correctly.
 * Run it on its own: right-click this file -> Run File (Shift + F6).
 */
public class ConfigurationTest {

    private static int passed = 0;
    private static int failed = 0;

    private static void check(String testName, boolean ok) {
        if (ok) {
            passed++;
            System.out.println("PASS  " + testName);
        } else {
            failed++;
            System.out.println("FAIL  " + testName);
        }
    }

    public static void main(String[] args) {
        EcoSystem system = ConfigureASystem.configure();

        // ----- 1. Structure: 1 network, 2 enterprises, 3 organizations, 4 roles -----
        System.out.println("--- Structure ---");
        check("1 network", system.getNetworkList().size() == 1);
        Network network = system.getNetworkList().get(0);
        check("2 enterprises", network.getEnterpriseDirectory().getEnterpriseList().size() == 2);

        int organizationCount = 0;
        ArrayList<Role.RoleType> businessRoles = new ArrayList<>();
        ArrayList<String> accountIds = new ArrayList<>();
        boolean idsUnique = true;
        for (Enterprise enterprise : network.getEnterpriseDirectory().getEnterpriseList()) {
            for (Organization organization : enterprise.getOrganizationDirectory().getOrganizationList()) {
                organizationCount++;
                for (UserAccount account : organization.getUserAccountDirectory().getUserAccountList()) {
                    if (!businessRoles.contains(account.getRole().getRoleType())) {
                        businessRoles.add(account.getRole().getRoleType());
                    }
                    if (accountIds.contains(account.getAccountId())) {
                        idsUnique = false;
                    }
                    accountIds.add(account.getAccountId());
                }
            }
        }
        check("3 organizations", organizationCount == 3);
        check("4 business roles", businessRoles.size() == 4);
        check("account IDs are unique", idsUnique);

        // ----- 2. Login -----
        System.out.println("--- Login ---");
        String pw = ConfigureASystem.DEMO_PASSWORD;
        UserAccount jack = system.authenticateUser("jack.smith", pw);    // Sales Representative
        UserAccount david = system.authenticateUser("david.jones", pw);  // Sales Manager
        UserAccount minh = system.authenticateUser("minh.nguyen", pw);   // Warehouse Staff
        UserAccount wei = system.authenticateUser("wei.wang", pw);       // Production Planner
        check("demo accounts can log in", jack != null && david != null && minh != null && wei != null);
        check("wrong password is refused", system.authenticateUser("jack.smith", "Wrong@2026") == null);
        check("unknown username is refused", system.authenticateUser("nobody.here", pw) == null);

        Enterprise importer = system.findEnterpriseOf(jack);
        Enterprise manufacturer = system.findEnterpriseOf(wei);
        Organization sales = system.findOrganizationOf(jack);
        Organization logistics = system.findOrganizationOf(minh);
        check("findNetworkOf finds the network", system.findNetworkOf(importer) == network);

        // ----- 3. Products -----
        System.out.println("--- Products ---");
        ArrayList<Product> products = network.getAllProducts();
        check("network has the manufacturer's 4 products", products.size() == 4);
        Product product = products.get(1);   // CD-101T
        check("product knows its manufacturer", product.getManufacturer() == manufacturer);

        // ----- 4. Price Approval: inside Sales -----
        System.out.println("--- Price Approval (inside Sales) ---");
        PriceApprovalRequest quote = new PriceApprovalRequest(jack, "Test Customer", product, 10, 99.00, null);
        sales.getWorkQueue().addWorkRequest(quote);
        jack.getWorkQueue().addWorkRequest(quote);
        check("new request is Pending", quote.getStatus() == WorkRequest.Status.PENDING);
        check("discount is calculated from the list price",
                Math.abs(quote.getDiscountPercent() - (109.00 - 99.00) / 109.00 * 100) < 0.001);
        check("a Sales Representative cannot approve", !quote.approve(jack, "self approval"));
        check("the Sales Manager approves", quote.approve(david, "OK"));
        check("status is now Approved", quote.getStatus() == WorkRequest.Status.APPROVED);
        check("cannot reject after approval", !quote.reject(david, "too late"));
        check("approved request is completed", quote.isCompleted());

        // ----- 5. Shipment: Sales -> Logistics (cross-organization) -----
        System.out.println("--- Shipment (Sales -> Logistics) ---");
        ShipmentRequest shipment = new ShipmentRequest(jack, "Test Customer", product, 10, "1 Test Road", null);
        logistics.getWorkQueue().addWorkRequest(shipment);
        jack.getWorkQueue().addWorkRequest(shipment);
        check("request crosses organizations", sales != logistics
                && logistics.getWorkQueue().getWorkRequestList().contains(shipment));
        check("cannot ship before picking", !shipment.ship(minh, "TRK123"));
        check("a Sales Representative cannot start picking", !shipment.startPicking(jack));
        check("Warehouse Staff starts picking", shipment.startPicking(minh));
        check("tracking number is required", !shipment.ship(minh, "  "));
        check("Warehouse Staff ships", shipment.ship(minh, "TRK123"));
        check("status is now Shipped and completed",
                shipment.getStatus() == WorkRequest.Status.SHIPPED && shipment.isCompleted());

        // ----- 6. Purchase Order: importer -> manufacturer (cross-enterprise) -----
        System.out.println("--- Purchase Order (importer -> manufacturer) ---");
        PurchaseOrderRequest order = new PurchaseOrderRequest(david, importer, product, 100, null);
        network.getWorkQueue().addWorkRequest(order);
        david.getWorkQueue().addWorkRequest(order);
        check("request crosses enterprises", order.getBuyer() == importer
                && order.getSupplier() == manufacturer && importer != manufacturer);
        check("total = quantity x factory price", Math.abs(order.getTotalAmount() - 100 * 62.00) < 0.001);
        check("warehouse cannot receive before it is shipped", !order.receive(minh));
        check("a Sales Manager cannot accept", !order.accept(david, null));
        check("Production Planner accepts", order.accept(wei, "3 weeks"));
        check("cannot ship before production starts", !order.ship(wei, null));
        check("Production Planner starts production", order.startProduction(wei));
        check("Production Planner ships", order.ship(wei, "Sea freight"));
        check("Warehouse Staff receives", order.receive(minh));
        check("status is now Received and completed",
                order.getStatus() == WorkRequest.Status.RECEIVED && order.isCompleted());
        check("history has 5 lines (created + 4 changes)", order.getHistory().size() == 5);
        System.out.print(order.getHistoryText());

        // ----- 7. Work queues -----
        System.out.println("--- Work queues ---");
        int sizeBefore = network.getWorkQueue().getWorkRequestList().size();
        network.getWorkQueue().addWorkRequest(order);
        check("the same request is not added twice", network.getWorkQueue().getWorkRequestList().size() == sizeBefore);
        check("sender's queue keeps what was sent", jack.getWorkQueue().getWorkRequestList().contains(quote)
                && jack.getWorkQueue().getWorkRequestList().contains(shipment));
        check("findById finds a request", network.getWorkQueue().findById(order.getRequestId()) == order);
        check("sample data: one PO waiting to be received",
                network.getWorkQueue().countByStatus(WorkRequest.Status.SHIPPED) == 1);

        System.out.println();
        System.out.println(passed + " passed, " + failed + " failed");
    }
}

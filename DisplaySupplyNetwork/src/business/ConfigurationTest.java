/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package business;

import business.enterprise.Enterprise;
import business.network.Network;
import business.organization.Organization;
import business.person.Person;
import business.product.Product;
import business.report.NetworkReport;
import business.role.Role;
import business.useraccount.UserAccount;
import business.util.Validator;
import business.workqueue.PriceApprovalRequest;
import business.workqueue.PurchaseOrderRequest;
import business.workqueue.ShipmentRequest;
import business.workqueue.WorkRequest;
import java.util.ArrayList;

/**
 *
 * @author jiahao zeng 
 * Test cases for the configuration module: builds the
 * system with ConfigureASystem and checks that the model behaves correctly. Run
 * it on its own: right-click this file -> Run File (Shift + F6).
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
        check("sample data: at least one PO waiting to be received",
                network.getWorkQueue().countByStatus(WorkRequest.Status.SHIPPED) >= 1);

        // ----- 8. Faker demo data -----
        System.out.println("--- Faker demo data ---");
        int staffCount = 0;
        boolean peopleValid = true;
        for (Enterprise enterprise : network.getEnterpriseDirectory().getEnterpriseList()) {
            for (Organization organization : enterprise.getOrganizationDirectory().getOrganizationList()) {
                for (UserAccount account : organization.getUserAccountDirectory().getUserAccountList()) {
                    staffCount++;
                    Person person = account.getPerson();
                    if (person == null || !Validator.isValidUsername(account.getUsername())
                            || Validator.checkPerson(person.getFirstName(), person.getLastName(),
                                    person.getEmail(), String.valueOf(person.getAge())) != null) {
                        peopleValid = false;
                    }
                }
            }
        }
        check("Faker added employees (more than the 4 demo staff)", staffCount > 4);
        check("every employee passes the same validation as the forms", peopleValid);
        // Index 2 = the first Faker sales rep (0 = jack.smith, 1 = david.jones)
        check("generated staff can log in with the demo password", system.authenticateUser(
                sales.getUserAccountDirectory().getUserAccountList().get(2).getUsername(), pw) != null);

        ArrayList<WorkRequest.Status> quoteStatuses = new ArrayList<>();
        boolean requestsValid = true;
        for (WorkRequest request : sales.getWorkQueue().getWorkRequestList()) {
            PriceApprovalRequest q = (PriceApprovalRequest) request;
            if (!quoteStatuses.contains(q.getStatus())) {
                quoteStatuses.add(q.getStatus());
            }
            if (!Validator.isValidText(q.getCustomerName(), 60) || !Validator.isValidQuantity(q.getQuantity())
                    || !Validator.isValidPrice(q.getQuotedPrice()) || q.getQuotedPrice() >= q.getListPrice()) {
                requestsValid = false;
            }
        }
        ArrayList<WorkRequest.Status> shipmentStatuses = new ArrayList<>();
        for (WorkRequest request : logistics.getWorkQueue().getWorkRequestList()) {
            ShipmentRequest s = (ShipmentRequest) request;
            if (!shipmentStatuses.contains(s.getStatus())) {
                shipmentStatuses.add(s.getStatus());
            }
            if (!Validator.isValidText(s.getCustomerName(), 60) || !Validator.isValidQuantity(s.getQuantity())
                    || !Validator.isValidText(s.getDeliveryAddress(), 120)) {
                requestsValid = false;
            }
        }
        ArrayList<WorkRequest.Status> orderStatuses = new ArrayList<>();
        for (WorkRequest request : network.getWorkQueue().getWorkRequestList()) {
            PurchaseOrderRequest o = (PurchaseOrderRequest) request;
            if (!orderStatuses.contains(o.getStatus())) {
                orderStatuses.add(o.getStatus());
            }
            if (!Validator.isValidQuantity(o.getQuantity()) || o.getBuyer() != importer || o.getSupplier() != manufacturer) {
                requestsValid = false;
            }
        }
        check("price approvals: Pending, Approved and Rejected all present", quoteStatuses.size() == 3);
        check("shipments: Pending, Picking and Shipped all present", shipmentStatuses.size() == 3);
        check("purchase orders: at least 4 different statuses", orderStatuses.size() >= 4);
        check("every generated request passes the same validation as the forms", requestsValid);

        // Same seed -> same data: build a second system and compare customer names
        EcoSystem second = ConfigureASystem.configure();
        Organization secondSales = second.findOrganizationOf(second.authenticateUser("jack.smith", pw));
        // "- 1": the test above added one extra quote to the first system
        boolean sameData = secondSales.getWorkQueue().getWorkRequestList().size() == sales.getWorkQueue().getWorkRequestList().size() - 1;
        for (int i = 0; sameData && i < secondSales.getWorkQueue().getWorkRequestList().size(); i++) {
            PriceApprovalRequest a = (PriceApprovalRequest) sales.getWorkQueue().getWorkRequestList().get(i);
            PriceApprovalRequest b = (PriceApprovalRequest) secondSales.getWorkQueue().getWorkRequestList().get(i);
            if (!a.getCustomerName().equals(b.getCustomerName())) {
                sameData = false;
            }
        }
        check("fixed seed: a second run generates the same data", sameData);

        // ----- 9. Reports -----
        System.out.println("--- Reports ---");
        NetworkReport report = new NetworkReport(network);
        int queueTotal = network.getWorkQueue().getWorkRequestList().size();
        for (Enterprise enterprise : network.getEnterpriseDirectory().getEnterpriseList()) {
            for (Organization organization : enterprise.getOrganizationDirectory().getOrganizationList()) {
                queueTotal += organization.getWorkQueue().getWorkRequestList().size();
            }
        }
        check("report counts every request exactly once", report.getRequestCount() == queueTotal);
        check("open + completed = all requests", report.countOpen() + report.countCompleted() == report.getRequestCount());
        check("the 3 types add up to all requests", report.countByType(NetworkReport.PRICE_APPROVAL)
                + report.countByType(NetworkReport.SHIPMENT) + report.countByType(NetworkReport.PURCHASE_ORDER)
                == report.getRequestCount());
        int orderStatusTotal = 0;
        for (WorkRequest.Status status : WorkRequest.Status.values()) {
            orderStatusTotal += report.countByTypeAndStatus(NetworkReport.PURCHASE_ORDER, status);
        }
        check("purchase order statuses add up to all purchase orders",
                orderStatusTotal == report.countByType(NetworkReport.PURCHASE_ORDER));

        double approvedValue = 0;
        for (WorkRequest request : sales.getWorkQueue().getWorkRequestList()) {
            if (request.getStatus() == WorkRequest.Status.APPROVED) {
                approvedValue += ((PriceApprovalRequest) request).getTotalAmount();
            }
        }
        check("approved quote value matches a sum over the Sales queue",
                Math.abs(report.getApprovedQuoteValue() - approvedValue) < 0.001);
        int quotesByReps = 0;
        for (UserAccount rep : report.getSalesReps()) {
            quotesByReps += report.countQuotesBy(rep);
        }
        check("quotes per sales rep add up to all quotes",
                quotesByReps == report.countByType(NetworkReport.PRICE_APPROVAL));
        check("approval rate is between 0 and 100", report.getApprovalRate() >= 0 && report.getApprovalRate() <= 100);

        NetworkReport empty = new NetworkReport(null);
        check("report for no network is all zero (no crash, no division by zero)",
                empty.getRequestCount() == 0 && empty.getApprovalRate() == 0
                && empty.getShipmentCompletionRate() == 0 && empty.getAverageApprovedDiscount() == 0);

        System.out.println();
        System.out.println(passed + " passed, " + failed + " failed");
    }
}

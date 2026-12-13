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
import business.role.Role;
import business.useraccount.UserAccount;
import business.util.Validator;
import business.workqueue.PriceApprovalRequest;
import business.workqueue.PurchaseOrderRequest;
import business.workqueue.ShipmentRequest;
import com.github.javafaker.Faker;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Random;

/**
 *
 * @author jiahao zeng
 * Uses java-faker to generate demo data: extra employees, and work requests in
 * different statuses, so every work area and the reports have realistic data.
 * Faker uses a fixed seed, so the same data is generated every time the app
 * starts (the demo and the tests can rely on it).
 */
public class FakerDataGenerator {

    public static final long SEED = 2026;

    private static final String[] QUOTE_NOTES = {
        "Repeat customer", "Competitor offered a lower price", "Large rollout planned next quarter",
        "New customer, first order", "Bundle with a robot chassis order"};
    private static final String[] APPROVE_COMMENTS = {
        "OK, good volume", "Approved for this order only", "Strategic account"};
    private static final String[] REJECT_COMMENTS = {
        "Discount too high", "Please quote closer to the list price", "Volume too small for this discount"};
    private static final String[] SHIPMENT_NOTES = {
        "Deliver on a weekday", "Call before delivery", "Loading dock at the back", "Urgent: customer demo next week"};
    private static final String[] ORDER_NOTES = {
        "Restock", "Q1 forecast", "For a large retail rollout", "Safety stock"};

    private final EcoSystem system;
    private final Faker faker;

    public FakerDataGenerator(EcoSystem system) {
        this.system = system;
        this.faker = new Faker(new Random(SEED));   // fixed seed = same data every run
    }

    /**
     * Generates all demo data. The organizations must already have their demo
     * accounts (at least one of each role) and the network must have products.
     */
    public void generate(Network network, Enterprise importer, Organization sales,
            Organization logistics, Organization production) {
        // 1. Extra employees with Faker names
        createEmployees(sales, Role.RoleType.SALES_REPRESENTATIVE, 3);
        createEmployees(logistics, Role.RoleType.WAREHOUSE_STAFF, 1);
        createEmployees(production, Role.RoleType.PRODUCTION_PLANNER, 1);

        ArrayList<UserAccount> salesReps = accountsWithRole(sales, Role.RoleType.SALES_REPRESENTATIVE);
        ArrayList<UserAccount> managers = accountsWithRole(sales, Role.RoleType.SALES_MANAGER);
        ArrayList<UserAccount> warehouseStaff = accountsWithRole(logistics, Role.RoleType.WAREHOUSE_STAFF);
        ArrayList<UserAccount> planners = accountsWithRole(production, Role.RoleType.PRODUCTION_PLANNER);
        ArrayList<Product> products = network.getAllProducts();
        if (salesReps.isEmpty() || managers.isEmpty() || warehouseStaff.isEmpty()
                || planners.isEmpty() || products.isEmpty()) {
            return;   // cannot build requests without people and products
        }

        // 2. Work requests of all 3 types, in different statuses
        createPriceApprovals(10, sales, salesReps, managers, products);
        createShipments(8, logistics, salesReps, warehouseStaff, products);
        createPurchaseOrders(8, network, importer, managers, planners, warehouseStaff, products);
    }

    // ----- Employees -----
    private void createEmployees(Organization organization, Role.RoleType roleType, int count) {
        int created = 0;
        int attempts = 0;
        while (created < count && attempts < count * 10) {
            attempts++;
            String firstName = faker.name().firstName();
            String lastName = faker.name().lastName();
            String username = makeUsername(firstName, lastName);
            if (username == null || !Validator.isValidName(firstName) || !Validator.isValidName(lastName)) {
                continue;   // this name does not fit our rules: try another one
            }
            int age = faker.number().numberBetween(22, 61);   // 22 - 60
            Person person = organization.getPersonDirectory().createPerson(
                    firstName, lastName, username + "@example.com", age);
            UserAccount account = organization.getUserAccountDirectory().createUserAccount(
                    username, ConfigureASystem.DEMO_PASSWORD, person, Role.createRole(roleType));
            if (account == null) {
                organization.getPersonDirectory().removePerson(person);   // undo: no person without an account
                continue;
            }
            created++;
        }
    }

    /**
     * "first.last" in lower case with English letters only (e.g. "D'Angelo"
     * becomes "dangelo"), at most 18 characters. A number is added if the
     * name is too short or already taken. Returns null if no valid username
     * could be made.
     */
    private String makeUsername(String firstName, String lastName) {
        String base = lettersOnly(firstName) + "." + lettersOnly(lastName);
        if (base.length() > Validator.USERNAME_MAX_LENGTH - 2) {
            base = base.substring(0, Validator.USERNAME_MAX_LENGTH - 2);
        }
        String username = base;
        int number = 1;
        while (username.length() < Validator.USERNAME_MIN_LENGTH || !system.isUsernameAvailable(username)) {
            if (number > 99) {
                return null;
            }
            username = base + number;
            number++;
        }
        if (!Validator.isValidUsername(username)) {
            return null;
        }
        return username;
    }

    private String lettersOnly(String text) {
        String result = "";
        for (int i = 0; i < text.length(); i++) {
            char c = Character.toLowerCase(text.charAt(i));
            if (c >= 'a' && c <= 'z') {
                result = result + c;
            }
        }
        return result;
    }

    private ArrayList<UserAccount> accountsWithRole(Organization organization, Role.RoleType roleType) {
        ArrayList<UserAccount> result = new ArrayList<>();
        for (UserAccount account : organization.getUserAccountDirectory().getUserAccountList()) {
            if (account.getRole() != null && account.getRole().getRoleType() == roleType) {
                result.add(account);
            }
        }
        return result;
    }

    // ----- Work requests -----
    private void createPriceApprovals(int count, Organization sales, ArrayList<UserAccount> salesReps,
            ArrayList<UserAccount> managers, ArrayList<Product> products) {
        for (int i = 0; i < count; i++) {
            UserAccount rep = pickAccount(salesReps);
            Product product = pickProduct(products);
            int quantity = faker.number().numberBetween(2, 41) * 10;   // 20 - 400
            int discount = faker.number().numberBetween(3, 21);         // 3% - 20% off the list price
            if (i % 5 == 4) {
                discount = faker.number().numberBetween(46, 51);        // a few deep discounts: below the factory price
            }
            double quotedPrice = round2(product.getListPrice() * (100 - discount) / 100.0);
            PriceApprovalRequest quote = new PriceApprovalRequest(rep, customerName(), product,
                    quantity, quotedPrice, pickText(QUOTE_NOTES));
            sales.getWorkQueue().addWorkRequest(quote);
            rep.getWorkQueue().addWorkRequest(quote);

            // What the manager has done so far
            int outcome = faker.number().numberBetween(0, 10);
            UserAccount manager = pickAccount(managers);
            if (quote.isBelowFactoryPrice()) {
                if (outcome >= 5) {
                    quote.reject(manager, "Below our factory price");
                }                                       // otherwise still Pending
            } else if (outcome >= 8) {
                quote.reject(manager, pickText(REJECT_COMMENTS));
            } else if (outcome >= 4) {
                quote.approve(manager, pickText(APPROVE_COMMENTS));
            }                                           // 0 - 3: still Pending
        }
    }

    private void createShipments(int count, Organization logistics, ArrayList<UserAccount> salesReps,
            ArrayList<UserAccount> warehouseStaff, ArrayList<Product> products) {
        for (int i = 0; i < count; i++) {
            UserAccount rep = pickAccount(salesReps);
            Product product = pickProduct(products);
            int quantity = faker.number().numberBetween(1, 21) * 10;   // 10 - 200
            ShipmentRequest shipment = new ShipmentRequest(rep, customerName(), product, quantity,
                    deliveryAddress(), pickText(SHIPMENT_NOTES));
            logistics.getWorkQueue().addWorkRequest(shipment);
            rep.getWorkQueue().addWorkRequest(shipment);

            // How far the warehouse has got: 0 - 2 Pending, 3 - 5 Picking, 6 - 9 Shipped
            int progress = faker.number().numberBetween(0, 10);
            UserAccount staff = pickAccount(warehouseStaff);
            if (progress >= 3) {
                shipment.startPicking(staff);
            }
            if (progress >= 6) {
                shipment.ship(staff, "TRK-" + faker.number().digits(8));
            }
        }
    }

    private void createPurchaseOrders(int count, Network network, Enterprise importer,
            ArrayList<UserAccount> managers, ArrayList<UserAccount> planners,
            ArrayList<UserAccount> warehouseStaff, ArrayList<Product> products) {
        for (int i = 0; i < count; i++) {
            UserAccount manager = pickAccount(managers);
            Product product = pickProduct(products);
            int quantity = faker.number().numberBetween(2, 21) * 50;   // 100 - 1000
            PurchaseOrderRequest order = new PurchaseOrderRequest(manager, importer, product,
                    quantity, pickText(ORDER_NOTES));
            network.getWorkQueue().addWorkRequest(order);
            manager.getWorkQueue().addWorkRequest(order);

            // How far the order has got: 0 Pending, 1 Accepted, 2 In Production, 3 Shipped, 4 Received
            int steps = faker.number().numberBetween(0, 5);
            UserAccount planner = pickAccount(planners);
            if (steps >= 1) {
                order.accept(planner, "Lead time " + faker.number().numberBetween(2, 7) + " weeks");
            }
            if (steps >= 2) {
                order.startProduction(planner);
            }
            if (steps >= 3) {
                order.ship(planner, "Sea freight, ETA " + LocalDate.now().plusDays(faker.number().numberBetween(14, 36)));
            }
            if (steps >= 4) {
                order.receive(pickAccount(warehouseStaff));
            }
        }
    }

    // ----- Small helpers -----
    private UserAccount pickAccount(ArrayList<UserAccount> accounts) {
        return accounts.get(faker.number().numberBetween(0, accounts.size()));
    }

    private Product pickProduct(ArrayList<Product> products) {
        return products.get(faker.number().numberBetween(0, products.size()));
    }

    private String pickText(String[] texts) {
        return texts[faker.number().numberBetween(0, texts.length)];
    }

    /**
     * A fictional company name from Faker, e.g. "Conroy Group". Long names
     * such as "Kessler, Morissette and Hand" are skipped (up to 10 tries), so
     * the tables can show the whole name.
     */
    private String customerName() {
        String name = faker.company().name();
        for (int i = 0; i < 10 && name.length() > 24; i++) {
            name = faker.company().name();
        }
        if (name.length() > 60) {
            name = name.substring(0, 60);   // still within the form's 60-character rule
        }
        return name;
    }

    /**
     * A fictional US address from Faker, e.g. "741 Bruen Ramp, Strosinport, NV 88324".
     * Long ones are skipped (up to 10 tries) so the tables can show them.
     */
    private String deliveryAddress() {
        String address = makeAddress();
        for (int i = 0; i < 10 && address.length() > 40; i++) {
            address = makeAddress();
        }
        if (address.length() > 120) {
            address = address.substring(0, 120);   // within the form's 120-character rule
        }
        return address;
    }

    private String makeAddress() {
        String zip = faker.address().zipCode();
        if (zip.length() > 5) {
            zip = zip.substring(0, 5);   // "85962-3575" -> "85962"
        }
        return faker.address().streetAddress() + ", " + faker.address().city() + ", "
                + faker.address().stateAbbr() + " " + zip;
    }

    /** Rounds a price to 2 decimals, e.g. 98.456 -> 98.46 */
    private double round2(double value) {
        return Math.round(value * 100) / 100.0;
    }
}
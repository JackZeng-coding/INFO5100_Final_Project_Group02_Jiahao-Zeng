/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package business;

import business.enterprise.Enterprise;
import business.enterprise.ManufacturerEnterprise;
import business.network.Network;
import business.organization.Organization;
import business.person.Person;
import business.product.Product;
import business.role.EnterpriseAdminRole;
import business.role.ProductionPlannerRole;
import business.role.SalesManagerRole;
import business.role.SalesRepresentativeRole;
import business.role.SystemAdminRole;
import business.role.WarehouseStaffRole;
import business.useraccount.UserAccount;
import business.workqueue.PriceApprovalRequest;
import business.workqueue.PurchaseOrderRequest;
import business.workqueue.ShipmentRequest;

/**
 *
 * @author jiahao zeng
 * Configuration module: builds the starting data of the system.
 * It creates the fixed structure, one demo account per role, the
 * manufacturer's products and a few sample work requests, then lets
 * FakerDataGenerator add more employees and work requests.
 * All company names, products and prices are fictional.
 */
public class ConfigureASystem {

    public static final String DEMO_PASSWORD = "Demo@2026";

    public static EcoSystem configure() {
        EcoSystem system = new EcoSystem();

        // ----- System Admin -----
        Person sysAdmin = system.getPersonDirectory().createPerson("System", "Admin", "sysadmin@example.com", 40);
        system.getUserAccountDirectory().createUserAccount("sysadmin", DEMO_PASSWORD, sysAdmin, new SystemAdminRole());

        // ----- Network -----
        Network network = system.createNetwork("US-China Display Supply Network");

        // ----- Enterprise A: US importer / brand owner -----
        Enterprise importer = network.getEnterpriseDirectory().createEnterprise(
                Enterprise.EnterpriseType.IMPORTER, "Orion Robotics Imports Inc.", "United States");
        Person usAdmin = importer.getPersonDirectory().createPerson("Kathy", "Carter", "kathy.carter@example.com", 45);
        importer.getUserAccountDirectory().createUserAccount("kathy.carter", DEMO_PASSWORD, usAdmin, new EnterpriseAdminRole());

        Organization sales = importer.createOrganization(Organization.OrganizationType.SALES, "Sales");
        Person jack = sales.getPersonDirectory().createPerson("Jack", "Smith", "jack.smith@example.com", 28);
        UserAccount jackAccount = sales.getUserAccountDirectory().createUserAccount(
                "jack.smith", DEMO_PASSWORD, jack, new SalesRepresentativeRole());
        Person david = sales.getPersonDirectory().createPerson("David", "Jones", "david.jones@example.com", 50);
        UserAccount davidAccount = sales.getUserAccountDirectory().createUserAccount(
                "david.jones", DEMO_PASSWORD, david, new SalesManagerRole());

        Organization logistics = importer.createOrganization(Organization.OrganizationType.LOGISTICS, "Logistics");
        Person minh = logistics.getPersonDirectory().createPerson("Minh", "Nguyen", "minh.nguyen@example.com", 35);
        logistics.getUserAccountDirectory().createUserAccount("minh.nguyen", DEMO_PASSWORD, minh, new WarehouseStaffRole());

        // ----- Enterprise B: China LCD manufacturer -----
        Enterprise manufacturer = network.getEnterpriseDirectory().createEnterprise(
                Enterprise.EnterpriseType.MANUFACTURER, "Craftman Display Manufacturing Co., Ltd.", "China");
        Person cnAdmin = manufacturer.getPersonDirectory().createPerson("Ming", "Li", "ming.li@example.com", 47);
        manufacturer.getUserAccountDirectory().createUserAccount("ming.li", DEMO_PASSWORD, cnAdmin, new EnterpriseAdminRole());

        Organization production = manufacturer.createOrganization(Organization.OrganizationType.PRODUCTION, "Production");
        Person wei = production.getPersonDirectory().createPerson("Wei", "Wang", "wei.wang@example.com", 33);
        UserAccount weiAccount = production.getUserAccountDirectory().createUserAccount(
                "wei.wang", DEMO_PASSWORD, wei, new ProductionPlannerRole());

        // ----- Products: the manufacturer's catalog (factory price, US list price) -----
        // createEnterprise() returns the parent type Enterprise, so we cast it
        // back to ManufacturerEnterprise to reach createProduct()
        ManufacturerEnterprise craftman = (ManufacturerEnterprise) manufacturer;
        craftman.createProduct("CD-070T", "7-inch IPS touch display, 1024x600", 38.00, 69.00);
        Product cd101 = craftman.createProduct("CD-101T", "10.1-inch IPS touch display, 1280x800", 62.00, 109.00);
        Product cd133 = craftman.createProduct("CD-133H", "13.3-inch high-brightness display, 1920x1080", 95.00, 165.00);
        craftman.createProduct("CD-156S", "15.6-inch sunlight-readable display, 1920x1080", 128.00, 219.00);

        // ----- Sample work requests (more will be generated with Faker later) -----
        // Each request goes into TWO queues: the receiver's queue (to handle it)
        // and the sender's account queue (to track what was sent).

        // 1. Price Approval, inside Sales: one waiting, one already approved
        PriceApprovalRequest quote1 = new PriceApprovalRequest(jackAccount, "Silverleaf Patrol Systems",
                cd101, 200, 98.00, "Repeat customer, competitor offered $99");
        sales.getWorkQueue().addWorkRequest(quote1);
        jackAccount.getWorkQueue().addWorkRequest(quote1);

        PriceApprovalRequest quote2 = new PriceApprovalRequest(jackAccount, "Maplecrest Retail Group",
                cd133, 50, 155.00, "First order");
        sales.getWorkQueue().addWorkRequest(quote2);
        jackAccount.getWorkQueue().addWorkRequest(quote2);
        quote2.approve(davidAccount, "OK for the first order");

        // 2. Shipment Request, Sales -> Logistics (cross-organization): waiting for the warehouse
        ShipmentRequest shipment1 = new ShipmentRequest(jackAccount, "Maplecrest Retail Group",
                cd133, 50, "2400 Lakeview Ave, San Jose, CA 95112", "Deliver before 12/20");
        logistics.getWorkQueue().addWorkRequest(shipment1);
        jackAccount.getWorkQueue().addWorkRequest(shipment1);

        // 3. Purchase Order, importer -> manufacturer (cross-enterprise):
        //    kept in the NETWORK's queue, because it belongs to both enterprises
        PurchaseOrderRequest po1 = new PurchaseOrderRequest(davidAccount, importer, cd101, 500,
                "Q1 stock for the patrol robot line");
        network.getWorkQueue().addWorkRequest(po1);
        davidAccount.getWorkQueue().addWorkRequest(po1);

        PurchaseOrderRequest po2 = new PurchaseOrderRequest(davidAccount, importer, cd133, 300, "Restock");
        network.getWorkQueue().addWorkRequest(po2);
        davidAccount.getWorkQueue().addWorkRequest(po2);
        po2.accept(weiAccount, "Lead time 3 weeks");
        po2.startProduction(weiAccount);
        po2.ship(weiAccount, "Sea freight, ETA 2027-01-05");   // waiting for the US warehouse to receive it

        
        // ----- Faker-generated demo data: extra employees and work requests -----
        new FakerDataGenerator(system).generate(network, importer, sales, logistics, production);
        
        return system;
    }
}

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package business;

import business.enterprise.Enterprise;
import business.network.Network;
import business.organization.Organization;
import business.person.Person;
import business.role.EnterpriseAdminRole;
import business.role.ProductionPlannerRole;
import business.role.SalesManagerRole;
import business.role.SalesRepresentativeRole;
import business.role.SystemAdminRole;
import business.role.WarehouseStaffRole;

/**
 *
 * @author jiahao zeng
 * Configuration module: builds the starting data of the system.
 * For now it creates the fixed structure and one demo account per role.
 * (Faker-generated data will be added in a later step.)
 * All company names are fictional.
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
        sales.getUserAccountDirectory().createUserAccount("jack.smith", DEMO_PASSWORD, jack, new SalesRepresentativeRole());
        Person david = sales.getPersonDirectory().createPerson("David", "Jones", "david.jones@example.com", 50);
        sales.getUserAccountDirectory().createUserAccount("david.jones", DEMO_PASSWORD, david, new SalesManagerRole());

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
        production.getUserAccountDirectory().createUserAccount("wei.wang", DEMO_PASSWORD, wei, new ProductionPlannerRole());

        return system;
    }
}
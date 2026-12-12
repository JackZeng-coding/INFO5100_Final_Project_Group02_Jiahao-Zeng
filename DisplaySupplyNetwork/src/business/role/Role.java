/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package business.role;

import business.EcoSystem;
import business.enterprise.Enterprise;
import business.organization.Organization;
import business.useraccount.UserAccount;
import javax.swing.JPanel;
import userinterface.PlaceholderJPanel;

/**
 *
 * @author jiahao zeng
 * Abstract parent of every role in the ecosystem. A Role
 * says WHAT a user account is allowed to do (which work area it opens).
 */
public abstract class Role {

    /**
     * The fixed list of role types in this system. 4 business roles + 2 admin
     * roles.
     */
    public enum RoleType {
        SYSTEM_ADMIN("System Admin"),
        ENTERPRISE_ADMIN("Enterprise Admin"),
        SALES_REPRESENTATIVE("Sales Representative"),
        SALES_MANAGER("Sales Manager"),
        WAREHOUSE_STAFF("Warehouse Staff"),
        PRODUCTION_PLANNER("Production Planner");

        private final String displayName;

        RoleType(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }

        @Override
        public String toString() {
            return displayName;
        }
    }

    public abstract RoleType getRoleType();

    /**
     * Creates the right Role subclass for a role type, the same idea as
     * createOrganization() in OrganizationDirectory. Returns null if type is
     * null.
     */
    public static Role createRole(RoleType type) {
        if (type == null) {
            return null;
        }
        switch (type) {
            case SYSTEM_ADMIN:
                return new SystemAdminRole();
            case ENTERPRISE_ADMIN:
                return new EnterpriseAdminRole();
            case SALES_REPRESENTATIVE:
                return new SalesRepresentativeRole();
            case SALES_MANAGER:
                return new SalesManagerRole();
            case WAREHOUSE_STAFF:
                return new WarehouseStaffRole();
            case PRODUCTION_PLANNER:
                return new ProductionPlannerRole();
            default:
                return null;
        }
    }

    /**
     * Builds the work area panel for this role. MainJFrame calls it after
     * login, without knowing which role it is (polymorphism). Default: a
     * placeholder panel. Each role subclass will override this when its real
     * work area is ready.
     *
     * @param userProcessContainer the CardLayout panel in MainJFrame (for
     * moving between screens)
     * @param account the logged-in account
     * @param organization the account's organization (null for admins)
     * @param enterprise the account's enterprise (null for the system admin)
     * @param system the root object of the whole system
     */
    public JPanel createWorkArea(JPanel userProcessContainer, UserAccount account,
            Organization organization, Enterprise enterprise, EcoSystem system) {
        String name = account.getUsername();
        if (account.getPerson() != null) {
            name = account.getPerson().getFullName();
        }
        String enterpriseName = "-";
        if (enterprise != null) {
            enterpriseName = enterprise.getName();
        }
        String organizationName = "-";
        if (organization != null) {
            organizationName = organization.getName();
        }
        String message = "<html><center>Welcome, " + name + "<br><br>"
                + "Role: " + getRoleType().getDisplayName() + "<br>"
                + "Enterprise: " + enterpriseName + "<br>"
                + "Organization: " + organizationName + "<br><br>"
                + "(Work area under construction)</center></html>";
        return new PlaceholderJPanel(message);
    }

    @Override
    public String toString() {
        return getRoleType().getDisplayName();
    }
}

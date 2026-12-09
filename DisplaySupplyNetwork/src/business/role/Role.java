/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package business.role;

/**
 *
 * @author jiahao zeng
 * Abstract parent of every role in the ecosystem. A Role
 * says WHAT a user account is allowed to do (which work area it opens).
 */
public abstract class Role {

    /**
     * The fixed list of role types in this system. 
     * 4 business roles + 2 admin roles.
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

    @Override
    public String toString() {
        return getRoleType().getDisplayName();
    }
}

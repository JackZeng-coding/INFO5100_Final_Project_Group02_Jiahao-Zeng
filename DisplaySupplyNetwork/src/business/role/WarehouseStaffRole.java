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
import userinterface.warehouse.WarehouseWorkAreaJPanel;

/**
 *
 * @author jiahao zeng
 */
public class WarehouseStaffRole extends Role {

    @Override
    public RoleType getRoleType() {
        return RoleType.WAREHOUSE_STAFF;
    }

    @Override
    public JPanel createWorkArea(JPanel userProcessContainer, UserAccount account,
            Organization organization, Enterprise enterprise, EcoSystem system) {
        if (organization == null || enterprise == null) {
            // Should never happen (every warehouse staff member works in an organization),
            // but then show the parent's placeholder panel instead of crashing
            return super.createWorkArea(userProcessContainer, account, organization, enterprise, system);
        }
        return new WarehouseWorkAreaJPanel(userProcessContainer, account, organization, enterprise, system);
    }
}

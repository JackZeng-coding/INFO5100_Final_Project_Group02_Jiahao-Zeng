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
import userinterface.production.ProductionPlannerWorkAreaJPanel;

/**
 *
 * @author jiahao zeng
 */
public class ProductionPlannerRole extends Role {

    @Override
    public RoleType getRoleType() {
        return RoleType.PRODUCTION_PLANNER;
    }

    @Override
    public JPanel createWorkArea(JPanel userProcessContainer, UserAccount account,
            Organization organization, Enterprise enterprise, EcoSystem system) {
        if (organization == null || enterprise == null) {
            // Should never happen (every production planner works in an organization),
            // but then show the parent's placeholder panel instead of crashing
            return super.createWorkArea(userProcessContainer, account, organization, enterprise, system);
        }
        return new ProductionPlannerWorkAreaJPanel(userProcessContainer, account, organization, enterprise, system);
    }
}

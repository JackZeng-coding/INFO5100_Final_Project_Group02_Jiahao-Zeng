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
import userinterface.enterpriseadmin.EnterpriseAdminWorkAreaJPanel;

/**
 *
 * @author jiahao zeng
 */

public class EnterpriseAdminRole extends Role {

    @Override
    public RoleType getRoleType() {
        return RoleType.ENTERPRISE_ADMIN;
    }

    @Override
    public JPanel createWorkArea(JPanel userProcessContainer, UserAccount account,
            Organization organization, Enterprise enterprise, EcoSystem system) {
        if (enterprise == null) {
            // Should never happen (every enterprise admin belongs to an enterprise),
            // but then show the parent's placeholder panel instead of crashing
            return super.createWorkArea(userProcessContainer, account, organization, enterprise, system);
        }
        return new EnterpriseAdminWorkAreaJPanel(userProcessContainer, account, enterprise, system);
    }
}

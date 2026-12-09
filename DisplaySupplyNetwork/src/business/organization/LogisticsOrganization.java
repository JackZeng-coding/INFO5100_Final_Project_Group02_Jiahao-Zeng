/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package business.organization;

import business.role.Role;
import java.util.ArrayList;
/**
 *
 * @author jiahao zeng
 */
public class LogisticsOrganization extends Organization {

    public LogisticsOrganization(String name) {
        super(name);
    }

    @Override
    public OrganizationType getOrganizationType() {
        return OrganizationType.LOGISTICS;
    }

    @Override
    public ArrayList<Role.RoleType> getSupportedRoles() {
        ArrayList<Role.RoleType> roles = new ArrayList<>();
        roles.add(Role.RoleType.WAREHOUSE_STAFF);
        return roles;
    }
}
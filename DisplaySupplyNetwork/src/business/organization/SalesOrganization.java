/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package business.organization;

import business.role.Role;
import java.util.ArrayList;
/**
 *
 * @author jiahaozeng
 */
public class SalesOrganization extends Organization {

    public SalesOrganization(String name) {
        super(name);
    }

    @Override
    public OrganizationType getOrganizationType() {
        return OrganizationType.SALES;
    }

    @Override
    public ArrayList<Role.RoleType> getSupportedRoles() {
        ArrayList<Role.RoleType> roles = new ArrayList<>();
        roles.add(Role.RoleType.SALES_REPRESENTATIVE);
        roles.add(Role.RoleType.SALES_MANAGER);
        return roles;
    }
}
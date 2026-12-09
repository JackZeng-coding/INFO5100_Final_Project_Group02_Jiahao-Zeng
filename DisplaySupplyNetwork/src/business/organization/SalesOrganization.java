/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package business.organization;

import business.role.Role;
import java.util.List;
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
    public List<Role.RoleType> getSupportedRoles() {
        return List.of(Role.RoleType.SALES_REPRESENTATIVE, Role.RoleType.SALES_MANAGER);
    }
}
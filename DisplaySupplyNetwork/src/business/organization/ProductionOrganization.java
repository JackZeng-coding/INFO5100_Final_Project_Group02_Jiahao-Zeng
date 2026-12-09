/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package business.organization;

import business.role.Role;
import java.util.List;
/**
 *
 * @author jiahao zeng
 */
public class ProductionOrganization extends Organization {

    public ProductionOrganization(String name) {
        super(name);
    }

    @Override
    public OrganizationType getOrganizationType() {
        return OrganizationType.PRODUCTION;
    }

    @Override
    public List<Role.RoleType> getSupportedRoles() {
        return List.of(Role.RoleType.PRODUCTION_PLANNER);
    }
}
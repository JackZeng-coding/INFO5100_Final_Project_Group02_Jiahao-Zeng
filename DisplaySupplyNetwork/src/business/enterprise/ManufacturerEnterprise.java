/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package business.enterprise;

import business.organization.Organization;
import java.util.ArrayList;

/**
 *
 * @author jiahao zeng
 * China LCD manufacturer: has production lines, no US customers.
 */
public class ManufacturerEnterprise extends Enterprise {

    public ManufacturerEnterprise(String name, String country) {
        super(name, country);
    }

    @Override
    public EnterpriseType getEnterpriseType() {
        return EnterpriseType.MANUFACTURER;
    }

    @Override
    public ArrayList<Organization.OrganizationType> getSupportedOrganizationTypes() {
        ArrayList<Organization.OrganizationType> types = new ArrayList<>();
        types.add(Organization.OrganizationType.PRODUCTION);
        return types;
    }
}

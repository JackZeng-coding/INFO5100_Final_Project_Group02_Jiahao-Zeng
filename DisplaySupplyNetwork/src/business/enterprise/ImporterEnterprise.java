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
 * US importer / brand owner: has customers and sales channels, but no factory.
 */
public class ImporterEnterprise extends Enterprise {

    public ImporterEnterprise(String name, String country) {
        super(name, country);
    }

    @Override
    public EnterpriseType getEnterpriseType() {
        return EnterpriseType.IMPORTER;
    }

    @Override
    public ArrayList<Organization.OrganizationType> getSupportedOrganizationTypes() {
        ArrayList<Organization.OrganizationType> types = new ArrayList<>();
        types.add(Organization.OrganizationType.SALES);
        types.add(Organization.OrganizationType.LOGISTICS);
        return types;
    }
}

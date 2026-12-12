/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package business.enterprise;

import java.util.ArrayList;

/**
 *
 * @author jiahao zeng
 * Holds and manages the enterprises of one network.
 */

public class EnterpriseDirectory {

    private final ArrayList<Enterprise> enterpriseList;

    public EnterpriseDirectory() {
        enterpriseList = new ArrayList<>();
    }

    public ArrayList<Enterprise> getEnterpriseList() {
        return enterpriseList;
    }

    /**
     * Creates the right subclass for the given type. Returns null if type is null.
     */
    public Enterprise createEnterprise(Enterprise.EnterpriseType type, String name, String country) {
        if (type == null) {
            return null;
        }
        Enterprise enterprise;
        switch (type) {
            case IMPORTER:
                enterprise = new ImporterEnterprise(name, country);
                break;
            case MANUFACTURER:
                enterprise = new ManufacturerEnterprise(name, country);
                break;
            default:
                return null;
        }
        enterpriseList.add(enterprise);
        return enterprise;
    }

    public Enterprise findById(String enterpriseId) {
        if (enterpriseId == null) {
            return null;
        }
        for (Enterprise enterprise : enterpriseList) {
            if (enterprise.getEnterpriseId().equals(enterpriseId)) {
                return enterprise;
            }
        }
        return null;
    }

        /**
     * Finds an enterprise by name (case-insensitive). Returns null if not found.
     */
    public Enterprise findByName(String name) {
        if (name == null) {
            return null;
        }
        for (Enterprise enterprise : enterpriseList) {
            if (name.trim().equalsIgnoreCase(enterprise.getName())) {
                return enterprise;
            }
        }
        return null;
    }

    
    public boolean removeEnterprise(Enterprise enterprise) {
        return enterpriseList.remove(enterprise);
    }
}

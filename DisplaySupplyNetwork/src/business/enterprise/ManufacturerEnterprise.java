/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package business.enterprise;

import business.organization.Organization;
import business.product.Product;
import java.util.ArrayList;

/**
 *
 * @author jiahao zeng
 * China LCD manufacturer: has production lines, no US customers.
 */
public class ManufacturerEnterprise extends Enterprise {

    // The display models this manufacturer can produce (its product catalog)
    private final ArrayList<Product> productList;

    public ManufacturerEnterprise(String name, String country) {
        super(name, country);
        productList = new ArrayList<>();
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

    /**
     * Adds a display model to this manufacturer's catalog. The product
     * remembers its manufacturer (this), so a purchase order for it
     * automatically goes to the right supplier.
     */
    public Product createProduct(String modelNumber, String description,
            double factoryPrice, double listPrice) {
        Product product = new Product(modelNumber, description, factoryPrice, listPrice, this);
        productList.add(product);
        return product;
    }

    public ArrayList<Product> getProductList() {
        return productList;
    }
}

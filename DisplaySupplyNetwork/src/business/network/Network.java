/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package business.network;

import business.enterprise.Enterprise;
import business.enterprise.EnterpriseDirectory;
import business.enterprise.ManufacturerEnterprise;
import business.product.Product;
import business.workqueue.WorkQueue;
import java.util.ArrayList;

/**
 *
 * @author jiahao zeng
 * A collaboration network that connects enterprises across countries.
 */
public class Network {

    private static int counter = 1;

    private final String networkId;
    private String name;
    private final EnterpriseDirectory enterpriseDirectory;
    private final WorkQueue workQueue;   // purchase orders between enterprises

    public Network(String name) {
        this.networkId = String.format("NET%03d", counter++);
        this.name = name;
        this.enterpriseDirectory = new EnterpriseDirectory();
        this.workQueue = new WorkQueue();
    }

    public String getNetworkId() {
        return networkId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public EnterpriseDirectory getEnterpriseDirectory() {
        return enterpriseDirectory;
    }

    public WorkQueue getWorkQueue() {
        return workQueue;
    }

    /**
     * Every product of every manufacturer in this network. Only a
     * ManufacturerEnterprise has products, so the others are skipped.
     */
    public ArrayList<Product> getAllProducts() {
        ArrayList<Product> products = new ArrayList<>();
        for (Enterprise enterprise : enterpriseDirectory.getEnterpriseList()) {
            if (enterprise instanceof ManufacturerEnterprise) {
                ManufacturerEnterprise manufacturer = (ManufacturerEnterprise) enterprise;
                products.addAll(manufacturer.getProductList());
            }
        }
        return products;
    }

    @Override
    public String toString() {
        return name;
    }
}
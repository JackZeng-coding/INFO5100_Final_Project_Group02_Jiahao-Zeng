/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package userinterface.systemadmin;

import business.EcoSystem;
import business.network.Network;
import business.report.NetworkReport;
import business.useraccount.UserAccount;
import business.workqueue.WorkRequest;
import java.awt.CardLayout;
import javax.swing.JPanel;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author jiahao zeng
 */
public class NetworkReportJPanel extends javax.swing.JPanel {

    // The statuses of each request type, in the order they happen
    private static final WorkRequest.Status[] QUOTE_STATUSES = {
        WorkRequest.Status.PENDING, WorkRequest.Status.APPROVED, WorkRequest.Status.REJECTED};
    private static final WorkRequest.Status[] SHIPMENT_STATUSES = {
        WorkRequest.Status.PENDING, WorkRequest.Status.PICKING, WorkRequest.Status.SHIPPED};
    private static final WorkRequest.Status[] ORDER_STATUSES = {
        WorkRequest.Status.PENDING, WorkRequest.Status.ACCEPTED, WorkRequest.Status.IN_PRODUCTION,
        WorkRequest.Status.SHIPPED, WorkRequest.Status.RECEIVED};

    private final JPanel userProcessContainer;
    private final EcoSystem system;

    /**
     * Creates new form NetworkReportJPanel
     */
    public NetworkReportJPanel(JPanel userProcessContainer, EcoSystem system) {
        initComponents();
        this.userProcessContainer = userProcessContainer;
        this.system = system;
        populateNetworkComboBox();
        showReport();
    }

    private void populateNetworkComboBox() {
        cmbNetwork.removeAllItems();
        for (Network network : system.getNetworkList()) {
            cmbNetwork.addItem(network);
        }
    }

    /**
     * Builds a new report for the selected network and fills the 3 tables. All
     * numbers come from NetworkReport; this panel only displays them.
     */
    private void showReport() {
        NetworkReport report = new NetworkReport((Network) cmbNetwork.getSelectedItem());
        populateSummaryTable(report);
        populateStatusTable(report);
        populateSalesRepTable(report);
    }

    private void populateSummaryTable(NetworkReport report) {
        DefaultTableModel model = (DefaultTableModel) tblSummary.getModel();
        model.setRowCount(0);
        addSummaryRow(model, "Enterprises", String.valueOf(report.getEnterpriseCount()));
        addSummaryRow(model, "Organizations", String.valueOf(report.getOrganizationCount()));
        addSummaryRow(model, "Employees (staff accounts)", String.valueOf(report.getEmployeeCount()));
        addSummaryRow(model, "Products in catalog", String.valueOf(report.getProductCount()));
        addSummaryRow(model, "Work requests (all types)", String.valueOf(report.getRequestCount()));
        addSummaryRow(model, "Open requests", String.valueOf(report.countOpen()));
        addSummaryRow(model, "Completed requests", String.valueOf(report.countCompleted()));
        addSummaryRow(model, "Approved quote value", String.format("$%,.2f", report.getApprovedQuoteValue()));
        addSummaryRow(model, "Est. gross margin (approved quotes)", String.format("$%,.2f", report.getApprovedGrossMargin()));
        addSummaryRow(model, "Average discount (approved quotes)", String.format("%.1f%%", report.getAverageApprovedDiscount()));
        addSummaryRow(model, "Quote approval rate", String.format("%.1f%%", report.getApprovalRate()));
        addSummaryRow(model, "Purchase order value (all)", String.format("$%,.2f", report.getOrderValue(null)));
        addSummaryRow(model, "PO value in transit (shipped)", String.format("$%,.2f", report.getOrderValue(WorkRequest.Status.SHIPPED)));
        addSummaryRow(model, "PO value received", String.format("$%,.2f", report.getOrderValue(WorkRequest.Status.RECEIVED)));
        addSummaryRow(model, "Shipment completion rate", String.format("%.1f%%", report.getShipmentCompletionRate()));
    }

    private void addSummaryRow(DefaultTableModel model, String metric, String value) {
        Object[] row = new Object[2];
        row[0] = metric;
        row[1] = value;
        model.addRow(row);
    }

    private void populateStatusTable(NetworkReport report) {
        DefaultTableModel model = (DefaultTableModel) tblStatus.getModel();
        model.setRowCount(0);
        addStatusRows(model, report, NetworkReport.PRICE_APPROVAL, QUOTE_STATUSES);
        addStatusRows(model, report, NetworkReport.SHIPMENT, SHIPMENT_STATUSES);
        addStatusRows(model, report, NetworkReport.PURCHASE_ORDER, ORDER_STATUSES);
    }

    /**
     * One row per status: how many requests of this type are in it, and their
     * share.
     */
    private void addStatusRows(DefaultTableModel model, NetworkReport report, String type,
            WorkRequest.Status[] statuses) {
        int total = report.countByType(type);
        for (WorkRequest.Status status : statuses) {
            int count = report.countByTypeAndStatus(type, status);
            Object[] row = new Object[4];
            row[0] = type;
            row[1] = status;
            row[2] = count;
            if (total == 0) {
                row[3] = "-";
            } else {
                row[3] = String.format("%.0f%%", count * 100.0 / total);
            }
            model.addRow(row);
        }
    }

    private void populateSalesRepTable(NetworkReport report) {
        DefaultTableModel model = (DefaultTableModel) tblSalesReps.getModel();
        model.setRowCount(0);
        for (UserAccount rep : report.getSalesReps()) {
            Object[] row = new Object[6];
            row[0] = rep;
            if (rep.getPerson() != null) {
                row[1] = rep.getPerson().getFullName();
            }
            row[2] = report.countQuotesBy(rep);
            row[3] = report.countApprovedQuotesBy(rep);
            row[4] = String.format("$%,.2f", report.getApprovedValueBy(rep));
            row[5] = report.countShipmentsBy(rep);
            model.addRow(row);
        }
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        btnBack = new javax.swing.JButton();
        lblNetwork = new javax.swing.JLabel();
        cmbNetwork = new javax.swing.JComboBox<>();
        btnRefresh = new javax.swing.JButton();
        lblSummary = new javax.swing.JLabel();
        lblStatus = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblStatus = new javax.swing.JTable();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblSummary = new javax.swing.JTable();
        lblSalesReps = new javax.swing.JLabel();
        jScrollPane3 = new javax.swing.JScrollPane();
        tblSalesReps = new javax.swing.JTable();
        lblTitle = new javax.swing.JLabel();

        btnBack.setText("<< Back");
        btnBack.addActionListener(this::btnBackActionPerformed);

        lblNetwork.setText("Network:");

        cmbNetwork.addActionListener(this::cmbNetworkActionPerformed);

        btnRefresh.setText("Refresh");
        btnRefresh.setToolTipText("");
        btnRefresh.addActionListener(this::btnRefreshActionPerformed);

        lblSummary.setFont(new java.awt.Font("Helvetica Neue", 1, 13)); // NOI18N
        lblSummary.setText("Key Figures");

        lblStatus.setFont(new java.awt.Font("Helvetica Neue", 1, 13)); // NOI18N
        lblStatus.setText("Work Requests by Status");

        tblStatus.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Request Type", "Status", "Count", "Share"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane1.setViewportView(tblStatus);
        if (tblStatus.getColumnModel().getColumnCount() > 0) {
            tblStatus.getColumnModel().getColumn(0).setPreferredWidth(130);
            tblStatus.getColumnModel().getColumn(1).setPreferredWidth(120);
            tblStatus.getColumnModel().getColumn(2).setPreferredWidth(80);
            tblStatus.getColumnModel().getColumn(3).setPreferredWidth(82);
        }

        tblSummary.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Metric", "Value"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane2.setViewportView(tblSummary);
        if (tblSummary.getColumnModel().getColumnCount() > 0) {
            tblSummary.getColumnModel().getColumn(0).setPreferredWidth(262);
            tblSummary.getColumnModel().getColumn(1).setPreferredWidth(150);
        }

        lblSalesReps.setFont(new java.awt.Font("Helvetica Neue", 1, 13)); // NOI18N
        lblSalesReps.setText("Sales Representative Performance");

        tblSalesReps.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Sales Rep", "Full Name", "Quotes", "Approved", "Approved Value", "Shipments"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane3.setViewportView(tblSalesReps);
        if (tblSalesReps.getColumnModel().getColumnCount() > 0) {
            tblSalesReps.getColumnModel().getColumn(0).setPreferredWidth(150);
            tblSalesReps.getColumnModel().getColumn(1).setPreferredWidth(190);
            tblSalesReps.getColumnModel().getColumn(2).setPreferredWidth(110);
            tblSalesReps.getColumnModel().getColumn(3).setPreferredWidth(110);
            tblSalesReps.getColumnModel().getColumn(4).setPreferredWidth(160);
            tblSalesReps.getColumnModel().getColumn(5).setPreferredWidth(130);
        }

        lblTitle.setFont(new java.awt.Font("Helvetica Neue", 1, 24)); // NOI18N
        lblTitle.setText("Network Reports");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(btnBack, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(layout.createSequentialGroup()
                .addGap(132, 132, 132)
                .addComponent(lblTitle, javax.swing.GroupLayout.PREFERRED_SIZE, 740, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(lblNetwork, javax.swing.GroupLayout.PREFERRED_SIZE, 70, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(layout.createSequentialGroup()
                .addGap(90, 90, 90)
                .addComponent(cmbNetwork, javax.swing.GroupLayout.PREFERRED_SIZE, 300, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(layout.createSequentialGroup()
                .addGap(410, 410, 410)
                .addComponent(btnRefresh, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(lblSummary, javax.swing.GroupLayout.PREFERRED_SIZE, 418, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 418, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(layout.createSequentialGroup()
                .addGap(454, 454, 454)
                .addComponent(lblStatus, javax.swing.GroupLayout.PREFERRED_SIZE, 418, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(layout.createSequentialGroup()
                .addGap(454, 454, 454)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 418, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(lblSalesReps, javax.swing.GroupLayout.PREFERRED_SIZE, 856, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 856, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(btnBack, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(lblTitle, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(layout.createSequentialGroup()
                .addGap(56, 56, 56)
                .addComponent(lblNetwork, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(layout.createSequentialGroup()
                .addGap(56, 56, 56)
                .addComponent(cmbNetwork, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(layout.createSequentialGroup()
                .addGap(56, 56, 56)
                .addComponent(btnRefresh, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(layout.createSequentialGroup()
                .addGap(96, 96, 96)
                .addComponent(lblSummary, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(layout.createSequentialGroup()
                .addGap(120, 120, 120)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 268, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(layout.createSequentialGroup()
                .addGap(96, 96, 96)
                .addComponent(lblStatus, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(layout.createSequentialGroup()
                .addGap(120, 120, 120)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 268, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(layout.createSequentialGroup()
                .addGap(400, 400, 400)
                .addComponent(lblSalesReps, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(layout.createSequentialGroup()
                .addGap(424, 424, 424)
                .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 176, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void btnRefreshActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRefreshActionPerformed
        // TODO add your handling code here:
        showReport();
    }//GEN-LAST:event_btnRefreshActionPerformed

    private void cmbNetworkActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbNetworkActionPerformed
        // TODO add your handling code here:
        showReport();
    }//GEN-LAST:event_cmbNetworkActionPerformed

    private void btnBackActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBackActionPerformed
        // TODO add your handling code here:
        userProcessContainer.remove(this);
        CardLayout layout = (CardLayout) userProcessContainer.getLayout();
        layout.previous(userProcessContainer);
    }//GEN-LAST:event_btnBackActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBack;
    private javax.swing.JButton btnRefresh;
    private javax.swing.JComboBox<Object> cmbNetwork;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JLabel lblNetwork;
    private javax.swing.JLabel lblSalesReps;
    private javax.swing.JLabel lblStatus;
    private javax.swing.JLabel lblSummary;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JTable tblSalesReps;
    private javax.swing.JTable tblStatus;
    private javax.swing.JTable tblSummary;
    // End of variables declaration//GEN-END:variables
}

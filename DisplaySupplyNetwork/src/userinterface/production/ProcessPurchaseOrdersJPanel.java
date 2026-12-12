/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package userinterface.production;

import business.enterprise.Enterprise;
import business.network.Network;
import business.product.Product;
import business.useraccount.UserAccount;
import business.util.Validator;
import business.workqueue.PurchaseOrderRequest;
import business.workqueue.WorkRequest;
import java.awt.CardLayout;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author jiahao zeng
 */
public class ProcessPurchaseOrdersJPanel extends javax.swing.JPanel {

    private final JPanel userProcessContainer;
    private final UserAccount account;     // the logged-in Production Planner
    private final Enterprise enterprise;   // the supplier: we only see orders sent to us
    private final Network network;         // its queue holds the purchase orders

    /**
     * Creates new form ProcessPurchaseOrdersJPanel
     */
    public ProcessPurchaseOrdersJPanel(JPanel userProcessContainer, UserAccount account,
            Enterprise enterprise, Network network) {
        initComponents();
        this.userProcessContainer = userProcessContainer;
        this.account = account;
        this.enterprise = enterprise;
        this.network = network;
        populateTable();
    }

    /**
     * Purchase orders sent to THIS manufacturer. Orders the factory still has
     * to work on (Pending, Accepted, In Production) are listed first.
     */
    private void populateTable() {
        DefaultTableModel model = (DefaultTableModel) tblOrders.getModel();
        model.setRowCount(0);
        lblNote.setText("Select an order to see the buyer's note.");
        if (network == null) {
            return;
        }
        // 1st pass: still in the factory
        for (WorkRequest request : network.getWorkQueue().getWorkRequestList()) {
            if (request instanceof PurchaseOrderRequest && !isLeftFactory(request)) {
                addRow(model, (PurchaseOrderRequest) request);
            }
        }
        // 2nd pass: already shipped or received
        for (WorkRequest request : network.getWorkQueue().getWorkRequestList()) {
            if (request instanceof PurchaseOrderRequest && isLeftFactory(request)) {
                addRow(model, (PurchaseOrderRequest) request);
            }
        }
    }

    /** True when the goods have left the factory (Shipped or Received). */
    private boolean isLeftFactory(WorkRequest request) {
        return request.getStatus() == WorkRequest.Status.SHIPPED
                || request.getStatus() == WorkRequest.Status.RECEIVED;
    }

    /** Adds the order only if it was sent to our own enterprise. */
    private void addRow(DefaultTableModel model, PurchaseOrderRequest order) {
        if (order.getSupplier() != enterprise) {
            return;
        }
        Object[] row = new Object[7];
        row[0] = order;
        row[1] = order.getBuyer();
        row[2] = modelOf(order.getProduct());
        row[3] = order.getQuantity();
        row[4] = String.format("$%,.2f", order.getTotalAmount());
        row[5] = order.getStatus();
        row[6] = order.getLastUpdated();
        model.addRow(row);
    }

    private String modelOf(Product product) {
        if (product == null) {
            return "-";
        }
        return product.getModelNumber();
    }

    /** The order in the selected row, or null if no row is selected. */
    private PurchaseOrderRequest getSelectedRequest() {
        int row = tblOrders.getSelectedRow();
        if (row < 0) {
            return null;
        }
        return (PurchaseOrderRequest) tblOrders.getValueAt(row, 0);
    }

    /**
     * Common checks before any status change. Returns the selected order, or
     * null (after showing a warning) if nothing can be done.
     */
    private PurchaseOrderRequest getOrderToProcess() {
        PurchaseOrderRequest selected = getSelectedRequest();
        if (selected == null) {
            showWarning("Please select an order in the table first.");
            return null;
        }
        if (!Validator.isValidOptionalText(txtComment.getText(), Validator.NOTE_MAX_LENGTH)) {
            showWarning("Comment: at most 200 characters.");
            return null;
        }
        return selected;
    }

    /** After a status change: refresh the table and tell the user the new status. */
    private void afterChange(PurchaseOrderRequest order) {
        populateTable();
        txtComment.setText("");
        JOptionPane.showMessageDialog(this, order.getRequestId() + " is now " + order.getStatus() + ".");
    }

    private void showWarning(String message) {
        JOptionPane.showMessageDialog(this, message, "Invalid input", JOptionPane.WARNING_MESSAGE);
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
        lblTitle = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblOrders = new javax.swing.JTable();
        lblNote = new javax.swing.JLabel();
        lblComment = new javax.swing.JLabel();
        txtComment = new javax.swing.JTextField();
        btnAccept = new javax.swing.JButton();
        btnStartProduction = new javax.swing.JButton();
        btnShip = new javax.swing.JButton();
        btnViewHistory = new javax.swing.JButton();

        btnBack.setText("<< Back");
        btnBack.addActionListener(this::btnBackActionPerformed);

        lblTitle.setFont(new java.awt.Font("Helvetica Neue", 1, 24)); // NOI18N
        lblTitle.setText("Process Purchase Orders");

        tblOrders.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Request ID", "Buyer", "Product", "Qty", "Total", "Status", "Last Updated"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblOrders.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblOrdersMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(tblOrders);
        if (tblOrders.getColumnModel().getColumnCount() > 0) {
            tblOrders.getColumnModel().getColumn(0).setPreferredWidth(80);
            tblOrders.getColumnModel().getColumn(1).setPreferredWidth(220);
            tblOrders.getColumnModel().getColumn(2).setPreferredWidth(80);
            tblOrders.getColumnModel().getColumn(3).setPreferredWidth(60);
            tblOrders.getColumnModel().getColumn(4).setPreferredWidth(110);
            tblOrders.getColumnModel().getColumn(5).setPreferredWidth(120);
            tblOrders.getColumnModel().getColumn(6).setPreferredWidth(186);
        }

        lblNote.setText("Select an order to see the buyer's note.");

        lblComment.setText("Comment:");

        btnAccept.setText("Accept Order");
        btnAccept.addActionListener(this::btnAcceptActionPerformed);

        btnStartProduction.setText("Start Production");
        btnStartProduction.addActionListener(this::btnStartProductionActionPerformed);

        btnShip.setText("Mark as Shipped");
        btnShip.addActionListener(this::btnShipActionPerformed);

        btnViewHistory.setText("View History");
        btnViewHistory.addActionListener(this::btnViewHistoryActionPerformed);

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
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 856, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(lblNote, javax.swing.GroupLayout.PREFERRED_SIZE, 856, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(lblComment, javax.swing.GroupLayout.PREFERRED_SIZE, 124, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(layout.createSequentialGroup()
                .addGap(144, 144, 144)
                .addComponent(txtComment, javax.swing.GroupLayout.PREFERRED_SIZE, 728, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(btnAccept, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(layout.createSequentialGroup()
                .addGap(186, 186, 186)
                .addComponent(btnStartProduction, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(layout.createSequentialGroup()
                .addGap(356, 356, 356)
                .addComponent(btnShip, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(layout.createSequentialGroup()
                .addGap(526, 526, 526)
                .addComponent(btnViewHistory, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE))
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
                .addGap(60, 60, 60)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 300, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(layout.createSequentialGroup()
                .addGap(372, 372, 372)
                .addComponent(lblNote, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(layout.createSequentialGroup()
                .addGap(408, 408, 408)
                .addComponent(lblComment, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(layout.createSequentialGroup()
                .addGap(408, 408, 408)
                .addComponent(txtComment, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(layout.createSequentialGroup()
                .addGap(464, 464, 464)
                .addComponent(btnAccept, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(layout.createSequentialGroup()
                .addGap(464, 464, 464)
                .addComponent(btnStartProduction, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(layout.createSequentialGroup()
                .addGap(464, 464, 464)
                .addComponent(btnShip, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(layout.createSequentialGroup()
                .addGap(464, 464, 464)
                .addComponent(btnViewHistory, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void btnBackActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBackActionPerformed
        userProcessContainer.remove(this);
        CardLayout layout = (CardLayout) userProcessContainer.getLayout();
        layout.previous(userProcessContainer);
    }//GEN-LAST:event_btnBackActionPerformed

    private void tblOrdersMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblOrdersMouseClicked
        PurchaseOrderRequest selected = getSelectedRequest();
        if (selected == null) {
            return;
        }
        String note = selected.getNote();
        if (note == null || note.isEmpty()) {
            note = "(no note)";
        }
        lblNote.setText("Note from " + selected.getSender() + " (" + selected.getBuyer() + "): " + note);
    }//GEN-LAST:event_tblOrdersMouseClicked

    private void btnAcceptActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAcceptActionPerformed
        PurchaseOrderRequest selected = getOrderToProcess();
        if (selected == null) {
            return;
        }
        // accept() returns false unless the order is Pending
        if (!selected.accept(account, txtComment.getText().trim())) {
            showWarning(selected.getRequestId() + " is " + selected.getStatus()
                    + ". Only Pending orders can be accepted.");
            return;
        }
        afterChange(selected);
    }//GEN-LAST:event_btnAcceptActionPerformed

    private void btnStartProductionActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnStartProductionActionPerformed
        PurchaseOrderRequest selected = getOrderToProcess();
        if (selected == null) {
            return;
        }
        // startProduction() returns false unless the order is Accepted
        if (!selected.startProduction(account)) {
            showWarning(selected.getRequestId() + " is " + selected.getStatus()
                    + ". Only Accepted orders can start production.");
            return;
        }
        afterChange(selected);
    }//GEN-LAST:event_btnStartProductionActionPerformed

    private void btnShipActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnShipActionPerformed
        PurchaseOrderRequest selected = getOrderToProcess();
        if (selected == null) {
            return;
        }
        if (selected.getStatus() != WorkRequest.Status.IN_PRODUCTION) {
            showWarning(selected.getRequestId() + " is " + selected.getStatus()
                    + ". Only orders In Production can be shipped.");
            return;
        }
        String comment = txtComment.getText().trim();
        if (comment.isEmpty()) {
            showWarning("Please enter the shipping details in Comment,\ne.g. Sea freight, ETA 2027-01-05");
            return;
        }
        if (!selected.ship(account, comment)) {
            showWarning("Could not ship " + selected.getRequestId() + ".");
            return;
        }
        afterChange(selected);
    }//GEN-LAST:event_btnShipActionPerformed

    private void btnViewHistoryActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnViewHistoryActionPerformed
        WorkRequest selected = getSelectedRequest();
        if (selected == null) {
            showWarning("Please select an order in the table first.");
            return;
        }
        JOptionPane.showMessageDialog(this, selected.getHistoryText(),
                selected.getRequestId() + " history", JOptionPane.INFORMATION_MESSAGE);
    }//GEN-LAST:event_btnViewHistoryActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAccept;
    private javax.swing.JButton btnBack;
    private javax.swing.JButton btnShip;
    private javax.swing.JButton btnStartProduction;
    private javax.swing.JButton btnViewHistory;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblComment;
    private javax.swing.JLabel lblNote;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JTable tblOrders;
    private javax.swing.JTextField txtComment;
    // End of variables declaration//GEN-END:variables
}

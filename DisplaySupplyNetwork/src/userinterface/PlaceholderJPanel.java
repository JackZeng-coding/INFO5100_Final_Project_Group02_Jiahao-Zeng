/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package userinterface;

import java.awt.BorderLayout;
import java.awt.Font;
import javax.swing.JLabel;
import javax.swing.JPanel;
/**
 *
 * @author jiahao zeng
 */


/**
 * This is a temporary work area: shows who logged in.
 * Each role will replace it with its real work area in later steps.
 */
public class PlaceholderJPanel extends JPanel {

    public PlaceholderJPanel(String message) {
        setLayout(new BorderLayout());
        JLabel messageLabel = new JLabel(message, JLabel.CENTER);
        messageLabel.setFont(new Font("Dialog", Font.PLAIN, 18));
        add(messageLabel, BorderLayout.CENTER);
    }
}
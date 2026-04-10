package com.healthfirst.util;

import com.healthfirst.model.CartItem;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import javax.swing.JOptionPane;
import java.awt.Component;

public class BillGeneratorUtil {

    public static void generateAndShowReceipt(Component parent, String cashierName, List<CartItem> cart) {
        StringBuilder receipt = new StringBuilder();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        
        receipt.append("=====================================\n");
        receipt.append("        HEALTHFIRST PHARMACY         \n");
        receipt.append("=====================================\n");
        receipt.append("Date: ").append(sdf.format(new Date())).append("\n");
        receipt.append("Cashier: ").append(cashierName).append("\n");
        receipt.append("-------------------------------------\n");
        receipt.append(String.format("%-20s %-5s %-10s\n", "Item", "Qty", "Subtotal"));
        receipt.append("-------------------------------------\n");
        
        double total = 0;
        for (CartItem item : cart) {
            receipt.append(String.format("%-20s %-5d $%-9.2f\n", 
                item.getMedicine().getName(), 
                item.getQuantity(), 
                item.getSubtotal()));
            total += item.getSubtotal();
        }
        
        receipt.append("-------------------------------------\n");
        receipt.append(String.format("TOTAL: $%.2f\n", total));
        receipt.append("=====================================\n");
        receipt.append("      Thank you for your visit!      \n");
        receipt.append("=====================================");

        // Option 1: Show in dialog
        JOptionPane.showMessageDialog(parent, receipt.toString(), "Sale Receipt", JOptionPane.INFORMATION_MESSAGE);
        
        // Option 2: Save to file (Desktop)
        try {
            String desktopPath = System.getProperty("user.home") + "/Desktop/";
            String filename = "Receipt_" + System.currentTimeMillis() + ".txt";
            File file = new File(desktopPath + filename);
            try (FileWriter writer = new FileWriter(file)) {
                writer.write(receipt.toString());
            }
        } catch (IOException e) {
            System.err.println("Failed to write receipt to desktop.");
        }
    }
}

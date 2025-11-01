package ui;

import dao.InvoiceDAO;
import model.Invoice;
import model.InvoiceItem;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.print.*;
import java.sql.SQLException;
import java.text.SimpleDateFormat;

public class InvoiceHandler {

    private InvoiceDAO invoiceDAO;

    public InvoiceHandler() {
        this.invoiceDAO = new InvoiceDAO();
    }

    // View invoice
    public void viewInvoice(JPanel parentPanel, String invoiceNumber) {
        try {
            Invoice invoice = invoiceDAO.getInvoiceWithItems(invoiceNumber);
            if (invoice == null) {
                JOptionPane.showMessageDialog(parentPanel, "Invoice not found!");
                return;
            }

            // Dialog
            JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(parentPanel), "Invoice Details: " + invoiceNumber, Dialog.ModalityType.APPLICATION_MODAL);
            dialog.setSize(650, 500);
            dialog.setLocationRelativeTo(parentPanel);
            dialog.setLayout(new BorderLayout(10, 10));
            dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

            String[] columns = {"Item ID", "Item Name", "Quantity", "Price", "Total"};
            DefaultTableModel model = new DefaultTableModel(columns, 0);
            JTable itemTable = new JTable(model);
            itemTable.setRowHeight(30);
            itemTable.setFillsViewportHeight(true);

            double totalAmount = 0;
            for (InvoiceItem item : invoice.getItems()) {
                model.addRow(new Object[]{
                        item.getItemId(),
                        item.getItemName(),
                        item.getQuantity(),
                        item.getPrice(),
                        item.getTotal()
                });
                totalAmount += item.getTotal();
            }
            JScrollPane scrollPane = new JScrollPane(itemTable);
            dialog.add(scrollPane, BorderLayout.CENTER);

            // Bottom panel with total and print button
            JPanel bottomPanel = new JPanel(new BorderLayout());
            JLabel lblTotal = new JLabel("Total Amount: " + totalAmount);
            lblTotal.setFont(new Font("Arial", Font.BOLD, 16));
            lblTotal.setHorizontalAlignment(SwingConstants.LEFT);

            JButton btnPrint = new JButton("Print");
            btnPrint.setFont(new Font("Arial", Font.PLAIN, 14));
            btnPrint.setPreferredSize(new Dimension(100, 35));

            btnPrint.addActionListener(e -> printInvoice(invoice, parentPanel));

            JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
            rightPanel.add(btnPrint);

            bottomPanel.add(lblTotal, BorderLayout.WEST);
            bottomPanel.add(rightPanel, BorderLayout.EAST);

            dialog.add(bottomPanel, BorderLayout.SOUTH);
            dialog.setVisible(true);

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(parentPanel, "Error fetching invoice: " + ex.getMessage());
        }
    }

    // Cancel invoice
    public void cancelInvoice(JPanel parentPanel, String invoiceNumber, Runnable refreshCallback) {
        int confirm = JOptionPane.showConfirmDialog(parentPanel, "Are you sure you want to cancel invoice " + invoiceNumber + "?", "Confirm Cancel", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                invoiceDAO.cancelInvoice(invoiceNumber);
                if (refreshCallback != null) {
                    refreshCallback.run();
                }
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(parentPanel, "Error canceling invoice: " + e.getMessage());
            }
        }
    }

    // Printing logic
    private void printInvoice(Invoice invoice, JPanel parentPanel) {
        PrinterJob job = PrinterJob.getPrinterJob();
        job.setJobName("Invoice: " + invoice.getInvoiceNumber());

        job.setPrintable((Graphics g, PageFormat pf, int pageIndex) -> {
            if (pageIndex > 0) return Printable.NO_SUCH_PAGE;

            Graphics2D g2d = (Graphics2D) g;
            g2d.translate(pf.getImageableX(), pf.getImageableY());

            int y = 20;
            g2d.setFont(new Font("Arial", Font.BOLD, 18));
            g2d.drawString("INVOICE", 200, y);
            y += 30;

            g2d.setFont(new Font("Arial", Font.PLAIN, 12));
            g2d.drawString("Invoice #: " + invoice.getInvoiceNumber(), 20, y);
            g2d.drawString("Date: " + new SimpleDateFormat("yyyy-MM-dd HH:mm").format(invoice.getInvoiceDate()), 400, y);
            y += 30;

            g2d.drawLine(20, y, 560, y);
            y += 20;

            g2d.setFont(new Font("Arial", Font.BOLD, 12));
            g2d.drawString("Item ID", 20, y);
            g2d.drawString("Item Name", 80, y);
            g2d.drawString("Qty", 300, y);
            g2d.drawString("Price", 350, y);
            g2d.drawString("Total", 450, y);
            y += 10;
            g2d.drawLine(20, y, 560, y);
            y += 20;

            g2d.setFont(new Font("Arial", Font.PLAIN, 12));
            double totalAmount = 0;
            for (InvoiceItem item : invoice.getItems()) {
                g2d.drawString(String.valueOf(item.getItemId()), 20, y);
                g2d.drawString(item.getItemName(), 80, y);
                g2d.drawString(String.valueOf(item.getQuantity()), 300, y);
                g2d.drawString(String.valueOf(item.getPrice()), 350, y);
                g2d.drawString(String.valueOf(item.getTotal()), 450, y);
                y += 20;
                totalAmount += item.getTotal();
            }

            y += 20;
            g2d.drawLine(20, y, 560, y);
            y += 20;

            g2d.setFont(new Font("Arial", Font.BOLD, 14));
            g2d.drawString("Grand Total: " + totalAmount, 350, y);

            return Printable.PAGE_EXISTS;
        });

        boolean ok = job.printDialog();
        if (ok) {
            new Thread(() -> {
                try {
                    job.print();
                } catch (PrinterException ex) {
                    SwingUtilities.invokeLater(() ->
                            JOptionPane.showMessageDialog(parentPanel, "Print error: " + ex.getMessage())
                    );
                }
            }).start();
        }
    }
}

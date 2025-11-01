package ui;

import dao.InvoiceDAO;
import dao.ItemDAO;
import model.Invoice;
import model.InvoiceItem;
import model.Item;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.sql.SQLException;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class CreateInvoicePanel extends JPanel {
    private JComboBox<String> cmbCategory;
    private JTextField txtSearch;
    private JButton btnSearch, btnAddItem, btnSaveInvoice;
    private JTable itemTable, invoiceTable;
    private JComboBox<String> cmbBillingType;
    private JLabel lblSubtotal, lblDiscount, lblGrandTotal,lblDiscountAmount;
    private JTextField txtDiscount;
    private DefaultTableModel invoiceModel;
    private DefaultTableModel itemModel;
    private List<Item> itemList = new ArrayList<>();
    private ItemDAO itemDAO = new ItemDAO();
    private InvoiceDAO invoiceDAO = new InvoiceDAO();
    private DecimalFormat df = new DecimalFormat("0.00");


    public CreateInvoicePanel() {
        setLayout(new BorderLayout(10, 10));
        setBackground(Color.WHITE);

        // ---------- Top Search Panel ----------
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        searchPanel.setBackground(Color.WHITE);

        cmbCategory = new JComboBox<>(new String[]{"All Categories", "General", "Beverage", "Grocery", "Electronics"});
        txtSearch = new JTextField(15);
        btnSearch = new JButton("Search");
        btnSearch.setFont(new Font("Arial", Font.BOLD, 14));
        btnSearch.setFocusPainted(false);

        searchPanel.add(new JLabel("Category:"));
        searchPanel.add(cmbCategory);
        searchPanel.add(new JLabel("         "));
        searchPanel.add(txtSearch);
        searchPanel.add(btnSearch);

        add(searchPanel, BorderLayout.NORTH);

        // ---------- Center Item Table ----------
        String[] itemCols = {"ID", "Item Code", "Item Name", "Category", "Retail Price", "Wholesale Price",""};
         itemModel = new DefaultTableModel(itemCols, 0){
            @Override
            public boolean isCellEditable(int row, int column) {
                // Only the last column (Action) is editable (button)
                return column == 6;
            }
        };
        itemTable = new JTable(itemModel);
        itemTable.setRowHeight(40);
        itemTable.setForeground(Color.BLACK);
        itemTable.setBackground(Color.WHITE);
        itemTable.setGridColor(new Color(230, 230, 230));
        itemTable.setFont(new Font("Arial", Font.PLAIN, 16));


        JTableHeader itemHeader = itemTable.getTableHeader();
        itemHeader.setFont(new Font("Arial", Font.BOLD, 18));
        itemHeader.setBackground(new Color(200, 200, 200));

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        for (int i = 0; i < itemTable.getColumnCount(); i++) {
            itemTable.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }
        JScrollPane itemScroll = new JScrollPane(itemTable);
        itemScroll.setPreferredSize(new Dimension(1200, 300));

        loadItemTableData();

        SwingUtilities.invokeLater(() -> {
            itemTable.getColumnModel().getColumn(6).setCellRenderer(new ButtonRenderer());
            itemTable.getColumnModel().getColumn(6).setCellEditor(new ButtonEditor());
        });

        btnAddItem = new JButton("Add Invoice");
        btnAddItem.setFont(new Font("Arial", Font.BOLD, 16));
        btnAddItem.setBackground(new Color(0, 123, 255));
        btnAddItem.setForeground(Color.WHITE);
        btnAddItem.setFocusPainted(false);
        btnAddItem.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JPanel itemPanel = new JPanel(new BorderLayout(10, 10));
        itemPanel.setBackground(Color.WHITE);
        itemPanel.add(itemScroll, BorderLayout.CENTER);

        add(itemPanel, BorderLayout.CENTER);

        // ---------- Bottom Invoice Table + Totals ----------
        String[] invoiceCols = {"Item ID", "Item Name", "Quantity", "Price", "Total",""};
        invoiceModel = new DefaultTableModel(invoiceCols, 0){
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 5;
            }
        };
        invoiceTable = new JTable(invoiceModel);
        invoiceTable.setRowHeight(40);
        invoiceTable.setFont(new Font("Arial", Font.PLAIN, 16));
        invoiceTable.setForeground(Color.BLACK);
        invoiceTable.setBackground(Color.WHITE);
        invoiceTable.setGridColor(new Color(230, 230, 230));

        JTableHeader invoiceHeader = invoiceTable.getTableHeader();
        invoiceHeader.setFont(new Font("Arial", Font.BOLD, 18));
        invoiceHeader.setBackground(new Color(200, 200, 200));

        for (int i = 0; i < invoiceTable.getColumnCount(); i++) {
            invoiceTable.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }

        JScrollPane invoiceScroll = new JScrollPane(invoiceTable);
        invoiceScroll.setPreferredSize(new Dimension(1200, 250));

        SwingUtilities.invokeLater(() -> {
            invoiceTable.getColumnModel().getColumn(5).setCellRenderer(new RemoveButtonRenderer());
            invoiceTable.getColumnModel().getColumn(5).setCellEditor(new RemoveButtonEditor());
        });

        cmbBillingType = new JComboBox<>(new String[]{"RETAIL", "WHOLESALE"});
        cmbBillingType.setFont(new Font("Arial", Font.BOLD, 14));

        lblSubtotal = new JLabel("Sub Total: 0.00");
        lblDiscount = new JLabel("Discount(%):");
        lblGrandTotal = new JLabel("Grand Total: 0.00");
        lblDiscountAmount = new JLabel("Discount Amount: 0.00");
        txtDiscount = new JTextField("0", 6);
        btnSaveInvoice = new JButton("Save Invoice");
        btnSaveInvoice.setBackground(new Color(9, 82, 52));
        btnSaveInvoice.setForeground(Color.WHITE);
        btnSaveInvoice.setFont(new Font("Arial", Font.BOLD, 16));

        JPanel bottomPanel = new JPanel(new GridLayout(2, 1, 10, 10));
        bottomPanel.setBackground(Color.WHITE);
        JPanel topRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        JPanel totalsRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));

        topRow.setBackground(Color.WHITE);
        totalsRow.setBackground(Color.WHITE);

        topRow.add(new JLabel("Billing Type:"));
        topRow.add(cmbBillingType);
        topRow.add(lblDiscount);
        topRow.add(txtDiscount);

        totalsRow.add(lblSubtotal);
        totalsRow.add(lblDiscountAmount);
        totalsRow.add(lblGrandTotal);
        totalsRow.add(btnSaveInvoice);

        bottomPanel.add(topRow);
        bottomPanel.add(totalsRow);

        JPanel invoicePanel = new JPanel(new BorderLayout(10, 10));
        invoicePanel.add(invoiceScroll, BorderLayout.CENTER);
        invoicePanel.add(bottomPanel, BorderLayout.SOUTH);

        add(invoicePanel, BorderLayout.SOUTH);

        // ---------- Actions ----------
        btnSearch.addActionListener(this::handleSearch);
        cmbCategory.addActionListener(e -> handleCategoryChange());
        txtSearch.addActionListener(e -> searchItems());
        btnAddItem.addActionListener(this::handleAddItem);
        btnSaveInvoice.addActionListener(this::handleSaveInvoice);
        txtDiscount.addActionListener(e -> calculateTotals());

        txtDiscount.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void changedUpdate(javax.swing.event.DocumentEvent e) { calculateTotals(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { calculateTotals(); }
            public void insertUpdate(javax.swing.event.DocumentEvent e) { calculateTotals(); }
        });

        cmbBillingType.addActionListener(e -> recalcPricesOnBillingTypeChange());

    }

    private void loadItemTableData() {
        itemModel.setRowCount(0);
        ItemDAO itemDAO = new ItemDAO();

        try {
            List<Item> items = itemDAO.findAllActive();
            System.out.println("Items fetched for invoice: " + items.size());
            for (Item item : items) {
                Object[] row = {
                        item.getId(),
                        item.getItemCode(),
                        item.getItemName(),
                        item.getCategoryName(),
                        df.format(item.getRetailPrice()),
                        df.format(item.getWholesalePrice()),
                        "Add Invoice"
                };
                itemModel.addRow(row);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading items: " + e.getMessage());
        }
    }

    private void handleSearch(ActionEvent e) {
        searchItems();
    }
    private void handleCategoryChange() {
        searchItems();
    }

    private void searchItems() {
        try {
            String keyword = txtSearch.getText().trim();
            String selectedCategory = cmbCategory.getSelectedItem().toString();
            boolean allCategories = selectedCategory.equalsIgnoreCase("All Categories");

            List<Item> results = itemDAO.search(keyword);

            if (!allCategories) {
                List<Item> filtered = new ArrayList<>();
                for (Item item : results) {
                    if (item.getCategoryName().equalsIgnoreCase(selectedCategory)) {
                        filtered.add(item);
                    }
                }
                results = filtered;
            }

            itemModel.setRowCount(0);
            for (Item i : results) {
                itemModel.addRow(new Object[]{
                        i.getId(),
                        i.getItemCode(),
                        i.getItemName(),
                        i.getCategoryName(),
                        df.format(i.getRetailPrice()),
                        df.format(i.getWholesalePrice()),
                        "Add Invoice"
                });
            }
            itemList = results;
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error searching items: " + ex.getMessage());
        }
    }


    private void addItemToInvoice(int itemId, String name, double price) {
        String qtyStr = JOptionPane.showInputDialog(this, "Enter quantity for " + name + ":", "1");
        if (qtyStr == null || qtyStr.trim().isEmpty()) return;

        int qty = Integer.parseInt(qtyStr);
        double total = qty * price;

        invoiceModel.addRow(new Object[]{itemId, name, qty, df.format(price), df.format(total)});
        calculateTotals();

        if (invoiceModel.getRowCount() > 0) {
            cmbBillingType.setEnabled(false);
        }
    }

    private void handleAddItem(ActionEvent e) {
        int row = itemTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select an item first!");
            return;
        }

        int itemId = (int) itemTable.getValueAt(row, 0);
        String name = (String) itemTable.getValueAt(row, 2);
        double retail = Double.parseDouble(itemTable.getValueAt(row, 4).toString());
        double wholesale = Double.parseDouble(itemTable.getValueAt(row, 5).toString());

        String billingType = cmbBillingType.getSelectedItem().toString();
        double price = billingType.equals("RETAIL") ? retail : wholesale;

        String qtyStr = JOptionPane.showInputDialog(this, "Enter quantity for " + name + ":", "1");
        if (qtyStr == null || qtyStr.trim().isEmpty()) return;

        int qty = Integer.parseInt(qtyStr);
        double total = qty * price;

        invoiceModel.addRow(new Object[]{itemId, name, qty, df.format(price), df.format(total)});
        calculateTotals();

        if (invoiceModel.getRowCount() > 0) {
            cmbBillingType.setEnabled(false);
        }
    }

    // Recalculate all prices if billing type changes: update price column from item table selection
    private void recalcPricesOnBillingTypeChange() {

        if (invoiceModel.getRowCount() == 0) return;
        String selectedType = cmbBillingType.getSelectedItem().toString();

        for (int i = 0; i < invoiceModel.getRowCount(); i++) {
            int itemId = Integer.parseInt(invoiceModel.getValueAt(i, 0).toString());
            Item found = itemList.stream().filter(it -> it.getId() == itemId).findFirst().orElse(null);;
            if (found != null) {
                double price = selectedType.equals("RETAIL") ? found.getRetailPrice() : found.getWholesalePrice();
                int qty = Integer.parseInt(invoiceModel.getValueAt(i, 2).toString());
                double total = price * qty;
                invoiceModel.setValueAt(df.format(price), i, 3);
                invoiceModel.setValueAt(df.format(total), i, 4);
            }
        }
        calculateTotals();
    }

    private void calculateTotals() {
        double subtotal = 0.0;
        for (int i = 0; i < invoiceModel.getRowCount(); i++) {
            subtotal += Double.parseDouble(invoiceModel.getValueAt(i, 4).toString());
        }

        double discountRate = 0.0;
        try {
            discountRate = Double.parseDouble(txtDiscount.getText().trim());
            if (discountRate < 0) discountRate = 0;
            if (discountRate > 100) discountRate = 100;
        } catch (NumberFormatException ignored) {}

        double discountAmount  = subtotal * discountRate / 100;
        double grandTotal = subtotal - discountAmount;

        lblSubtotal.setText("Subtotal: " + df.format(subtotal));
        lblGrandTotal.setText("Grand Total: " + df.format(grandTotal));
        lblDiscountAmount.setText("Discount Amount: "+df.format(discountAmount));

        txtDiscount.putClientProperty("discountAmount", discountAmount);
    }

    private void handleSaveInvoice(ActionEvent e) {
        if (invoiceModel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "No items added to invoice!");
            return;
        }
        double discountRate = 0.0;
        try {
            discountRate = Double.parseDouble(txtDiscount.getText().trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid discount rate!");
            return;
        }
        if (discountRate < 0 || discountRate > 100) {
            JOptionPane.showMessageDialog(this, "Discount rate must be between 0% and 100%!");
            return;
        }
        try {
            Invoice invoice = new Invoice();
            invoice.setInvoiceNumber(UUID.randomUUID().toString().substring(0, 8)); // auto-generate
            invoice.setBillingType(cmbBillingType.getSelectedItem().toString());

            double subtotal = 0.0;
            List<InvoiceItem> items = new ArrayList<>();

            for (int i = 0; i < invoiceModel.getRowCount(); i++) {
                InvoiceItem item = new InvoiceItem();
                item.setItemId(Integer.parseInt(invoiceModel.getValueAt(i, 0).toString()));
                item.setQuantity(Integer.parseInt(invoiceModel.getValueAt(i, 2).toString()));
                item.setPrice(Double.parseDouble(invoiceModel.getValueAt(i, 3).toString()));
                item.setTotal(Double.parseDouble(invoiceModel.getValueAt(i, 4).toString()));
                subtotal += item.getTotal();
                items.add(item);
            }

            invoice.setSubtotal(subtotal);
            double discountAmount = (double) txtDiscount.getClientProperty("discountAmount");
            invoice.setDiscount(discountAmount);
            invoice.setGrandTotal(subtotal - discountAmount);
            invoice.setItems(items);

            invoiceDAO.saveInvoice(invoice);
            JOptionPane.showMessageDialog(this, "Invoice saved successfully!");

            invoiceModel.setRowCount(0);
            calculateTotals();

            cmbBillingType.setEnabled(true);

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error saving invoice: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    // ButtonRenderer and ButtonEditor (for "Add Invoice" buttons)
    class ButtonRenderer extends JButton implements TableCellRenderer {
        public ButtonRenderer() {
            setOpaque(true);
            setBackground(new Color(28, 9, 97));
            setForeground(Color.WHITE);
            setFont(new Font("Arial", Font.BOLD, 14));
            setFocusPainted(false);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus,
                                                       int row, int column) {
            setText("Add Invoice");
            return this;
        }
    }


    class ButtonEditor extends DefaultCellEditor {
        protected JButton button;

        public ButtonEditor() {
            super(new JCheckBox());
            button = new JButton("Add Invoice");
            button.setOpaque(true);
            button.setBackground(new Color(28, 9, 97));
            button.setForeground(Color.WHITE);
            button.setFont(new Font("Arial", Font.BOLD, 14));
            button.setFocusPainted(false);

            button.addActionListener(e -> {
                fireEditingStopped();
                int selectedRow = itemTable.getSelectedRow();
                if (selectedRow >= 0) {
                    int itemId = Integer.parseInt(itemTable.getValueAt(selectedRow, 0).toString());
                    String name = itemTable.getValueAt(selectedRow, 2).toString();
                    double retail = Double.parseDouble(itemTable.getValueAt(selectedRow, 4).toString());
                    double wholesale = Double.parseDouble(itemTable.getValueAt(selectedRow, 5).toString());
                    String billingType = cmbBillingType.getSelectedItem().toString();
                    double price = billingType.equals("RETAIL") ? retail : wholesale;
                    addItemToInvoice(itemId, name, price);
                }
            });
        }

        @Override
        public Component getTableCellEditorComponent(JTable table, Object value,
                                                     boolean isSelected, int row, int column) {
            return button;
        }

        @Override
        public Object getCellEditorValue() {
            return "Add Invoice";
        }
    }

    // Removeinvoice button renderer/editor
    class RemoveButtonRenderer extends JButton implements TableCellRenderer {
        public RemoveButtonRenderer() {
            setOpaque(true);
            setBackground(new Color(102, 5, 14));
            setForeground(Color.WHITE);
            setFont(new Font("Arial", Font.BOLD, 14));
            setFocusPainted(false);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus,
                                                       int row, int column) {
            setText("Remove");
            return this;
        }
    }

    class RemoveButtonEditor extends DefaultCellEditor {
        protected JButton button;

        public RemoveButtonEditor() {
            super(new JCheckBox());
            button = new JButton("Remove");
            button.setOpaque(true);
            button.setBackground(new Color(102, 05, 14));
            button.setForeground(Color.WHITE);
            button.setFont(new Font("Arial", Font.BOLD, 14));
            button.setFocusPainted(false);

            button.addActionListener(e -> {
                fireEditingStopped();
                int selectedRow = invoiceTable.getSelectedRow();
                if (selectedRow >= 0) {
                    invoiceModel.removeRow(selectedRow);
                    calculateTotals();

                    if (invoiceModel.getRowCount() == 0) {
                        cmbBillingType.setEnabled(true);
                    }
                }
            });
        }

        @Override
        public Component getTableCellEditorComponent(JTable table, Object value,
                                                     boolean isSelected, int row, int column) {
            return button;
        }

        @Override
        public Object getCellEditorValue() {
            return "Remove";
        }
    }

}

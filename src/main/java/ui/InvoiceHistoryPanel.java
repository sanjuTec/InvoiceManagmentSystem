package ui;

import dao.InvoiceDAO;
import model.Invoice;
import model.InvoiceItem;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.print.PageFormat;
import java.awt.print.Printable;
import java.awt.print.PrinterException;
import java.awt.print.PrinterJob;
import java.util.List;
import java.sql.SQLException;
import java.text.SimpleDateFormat;

public class InvoiceHistoryPanel extends JPanel {
    private JTable invoiceTable;
    private DefaultTableModel tableModel;
    private JTextField txtInvoiceNumber;
    private JButton btnSearch, btnRefresh;
    private JSpinner startDateSpinner, endDateSpinner;
    private InvoiceDAO invoiceDAO = new InvoiceDAO();
    private InvoiceHandler invoiceHandler = new InvoiceHandler();



    public InvoiceHistoryPanel() {
        setLayout(new BorderLayout(10, 10));
        setBackground(Color.WHITE);
        initSearchPanel();
        initTablePanel();
        loadTableData();
    }

    private void initSearchPanel() {

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        searchPanel.setBackground(Color.WHITE);

        txtInvoiceNumber = new JTextField(15);
        btnSearch = new JButton("Search");
        btnRefresh = new JButton("Refresh");

        startDateSpinner = new JSpinner(new SpinnerDateModel());
        endDateSpinner = new JSpinner(new SpinnerDateModel());
        startDateSpinner.setEditor(new JSpinner.DateEditor(startDateSpinner, "yyyy-MM-dd"));
        endDateSpinner.setEditor(new JSpinner.DateEditor(endDateSpinner, "yyyy-MM-dd"));

        searchPanel.add(new JLabel("Invoice #:"));
        searchPanel.add(txtInvoiceNumber);
        searchPanel.add(new JLabel("Start Date:"));
        searchPanel.add(startDateSpinner);
        searchPanel.add(new JLabel("End Date:"));
        searchPanel.add(endDateSpinner);
        searchPanel.add(btnSearch);
        searchPanel.add(btnRefresh);

        add(searchPanel, BorderLayout.NORTH);

        btnSearch.addActionListener(e -> searchInvoices());
        btnRefresh.addActionListener(e -> loadTableData());

    }

    private void initTablePanel() {
        String[] columns = {"Invoice", "Date", "Billing Type", "Subtotal", "Discount", "Grand Total", " ", " "};
        tableModel = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int column) {
                return column == 6 || column == 7;
            }
        };

        invoiceTable = new JTable(tableModel);
        invoiceTable.setRowHeight(35);
        invoiceTable.setFont(new Font("Arial", Font.PLAIN, 14));

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        for (int i = 0; i < invoiceTable.getColumnCount(); i++) {
            invoiceTable.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }

        SwingUtilities.invokeLater(() -> {
            invoiceTable.getColumnModel().getColumn(6).setCellRenderer(new ButtonRenderer("View"));
            invoiceTable.getColumnModel().getColumn(6).setCellEditor(new ButtonEditor("View"));
            invoiceTable.getColumnModel().getColumn(7).setCellRenderer(new StatusButtonRenderer());
            invoiceTable.getColumnModel().getColumn(7).setCellEditor(new StatusButtonEditor());


        });

        JScrollPane scrollPane = new JScrollPane(invoiceTable);
        add(scrollPane, BorderLayout.CENTER);
    }

    public void loadTableData() {
        tableModel.setRowCount(0);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
        try {
            List<Invoice> invoices = invoiceDAO.getAllInvoices();
            for (Invoice inv : invoices) {
                tableModel.addRow(new Object[]{
                        inv.getInvoiceNumber(),
                        sdf.format(inv.getInvoiceDate()),
                        inv.getBillingType(),
                        inv.getSubtotal(),
                        inv.getDiscount(),
                        inv.getGrandTotal(),
                        "View",
                        inv.getStatus()
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading invoices: " + e.getMessage());
        }
    }

    private void searchInvoices() {
        String invoiceNumber = txtInvoiceNumber.getText().trim();
        java.util.Date startDate = (java.util.Date) startDateSpinner.getValue();
        java.util.Date endDate = (java.util.Date) endDateSpinner.getValue();

        tableModel.setRowCount(0);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
        try {
            List<Invoice> invoices = invoiceDAO.searchInvoices(invoiceNumber, startDate, endDate);
            for (Invoice inv : invoices) {
                tableModel.addRow(new Object[]{
                        inv.getInvoiceNumber(),
                        sdf.format(inv.getInvoiceDate()),
                        inv.getBillingType(),
                        inv.getSubtotal(),
                        inv.getDiscount(),
                        inv.getGrandTotal(),
                        "View",
                        inv.getStatus()
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Search error: " + e.getMessage());
        }
    }

    class ButtonRenderer extends JButton implements TableCellRenderer {
        private final String type;

        public ButtonRenderer(String type) {
            this.type = type;
            setOpaque(true);
            setFont(new Font("Arial", Font.BOLD, 12));
            if ("View".equals(type)) setBackground(new Color(9, 82, 52));
            if ("Cancel".equals(type)) setBackground(new Color(102, 5, 14));
            setForeground(Color.WHITE);
        }

        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            setText(type);
            return this;
        }
    }

    class StatusButtonRenderer extends JButton implements TableCellRenderer {
        public StatusButtonRenderer() {
            setOpaque(true);
            setFont(new Font("Arial", Font.BOLD, 12));
            setForeground(Color.WHITE);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            String status = (String) value;
            if ("ACTIVE".equalsIgnoreCase(status)) {
                setText("Active");
                setBackground(new Color(9, 82, 52)); // Green
            } else {
                setText("Canceled");
                setBackground(new Color(102, 5, 14)); // Red
            }
            return this;
        }
    }


    class ButtonEditor extends DefaultCellEditor {
        protected JButton button;
        private String label;
        private boolean clicked;
        private int row;
        private JTable table;

        public ButtonEditor(String type) {
            super(new JTextField());
            this.label = type;
            button = new JButton();
            button.setOpaque(true);
            button.setFont(new Font("Arial", Font.BOLD, 12));
            if ("View".equals(type)) button.setBackground(new Color(9, 82, 52));
            if ("Cancel".equals(type)) button.setBackground(new Color(102, 5, 14));
            button.setForeground(Color.WHITE);

            button.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    fireEditingStopped();
                    if ("View".equals(label)) {
                        invoiceHandler.viewInvoice(InvoiceHistoryPanel.this, (String) tableModel.getValueAt(row, 0));
                    } else if ("Cancel".equals(label)) {
                        invoiceHandler.cancelInvoice(InvoiceHistoryPanel.this, (String) table.getValueAt(row, 0), InvoiceHistoryPanel.this::loadTableData);
                    }
                }
            });
        }

        @Override
        public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row, int column) {
            this.table = table;
            this.row = row;
            button.setText(label);
            clicked = true;
            return button;
        }

        @Override
        public Object getCellEditorValue() {
            clicked = false;
            return label;
        }

        @Override
        public boolean stopCellEditing() {
            clicked = false;
            return super.stopCellEditing();
        }

        @Override
        protected void fireEditingStopped() {
            super.fireEditingStopped();
        }
    }

    class StatusButtonEditor extends DefaultCellEditor {
        protected JButton button;
        private boolean clicked;
        private int row;
        private JTable table;

        public StatusButtonEditor() {
            super(new JTextField());
            button = new JButton();
            button.setOpaque(true);
            button.setFont(new Font("Arial", Font.BOLD, 12));
            button.setForeground(Color.WHITE);

            button.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    fireEditingStopped();
                    String status = (String) table.getValueAt(row, 7);
                    if ("ACTIVE".equalsIgnoreCase(status)) {
                        invoiceHandler.cancelInvoice(InvoiceHistoryPanel.this, (String) table.getValueAt(row, 0), InvoiceHistoryPanel.this::loadTableData);
                    }
                }
            });
        }

        @Override
        public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row, int column) {
            this.table = table;
            this.row = row;
            clicked = true;

            String status = (String) value;
            if ("ACTIVE".equalsIgnoreCase(status)) {
                button.setText("Active");
                button.setBackground(new Color(9, 82, 52));
            } else {
                button.setText("Canceled");
                button.setBackground(new Color(102, 5, 14));
            }
            return button;
        }

        @Override
        public Object getCellEditorValue() {
            clicked = false;
            return table.getValueAt(row, 7);
        }

        @Override
        public boolean stopCellEditing() {
            clicked = false;
            return super.stopCellEditing();
        }

        @Override
        protected void fireEditingStopped() {
            super.fireEditingStopped();
        }
    }

}

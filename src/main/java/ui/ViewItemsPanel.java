package ui;

import dao.ItemDAO;
import model.Item;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

public class ViewItemsPanel extends JPanel {
    private JTable itemTable;
    private DefaultTableModel tableModel;
    private JComboBox<String> cmbCategory;
    private JTextField txtSearch;
    private JButton btnSearch;
    private List<Item> itemList = new ArrayList<>();
    private ItemDAO itemDAO = new ItemDAO();

    public ViewItemsPanel() {
        setLayout(new BorderLayout(10,10));
        setBackground(Color.WHITE);
        initSearchPanel();
        initTablePanel();
        loadTableData();
    }

    private void initSearchPanel(){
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

        btnSearch.addActionListener(e -> searchItems());
        cmbCategory.addActionListener(e -> searchItems());
        txtSearch.addActionListener(e -> searchItems());
    }

    private  void initTablePanel(){
        String[] columns = {"Code","Name","Category","Cost","Wholesale","Retail",
                "Label","Credit","Status","Image","Date","",""};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 11 || column == 12;
            }
        };

        itemTable = new JTable(tableModel);
        itemTable.setRowHeight(40);
        itemTable.setFont(new Font("Arial", Font.PLAIN, 16));
        itemTable.setForeground(Color.BLACK);
        itemTable.setBackground(Color.WHITE);
        itemTable.setGridColor(new Color(230, 230, 230));

        JTableHeader header = itemTable.getTableHeader();
        header.setFont(new Font("Arial", Font.BOLD, 18));
        header.setBackground(new Color(200, 200, 200));

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        for (int i = 0; i < itemTable.getColumnCount(); i++) {
            itemTable.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }

        // Custom Update/Delete button renderer + editor
        SwingUtilities.invokeLater(() -> {
            itemTable.getColumnModel().getColumn(11).setCellRenderer(new ButtonRenderer("Update")); //  Update button
            itemTable.getColumnModel().getColumn(11).setCellEditor(new ButtonEditor("Update"));
            itemTable.getColumnModel().getColumn(12).setCellRenderer(new ButtonRenderer("Delete")); //  Delete button
            itemTable.getColumnModel().getColumn(12).setCellEditor(new ButtonEditor("Delete"));
        });

        JScrollPane tableScroll = new JScrollPane(itemTable);
        tableScroll.setPreferredSize(new Dimension(1200, 400));

        add(tableScroll, BorderLayout.CENTER);
    }

    public void loadTableData() {
        tableModel.setRowCount(0);
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm");

        try {
            List<Item> items = itemDAO.findAllActive();
            itemList = items;
            System.out.println("Items fetched from DB: " + items.size());
            for (Item item : items) {
                Object[] row = {
                        item.getItemCode(),
                        item.getItemName(),
                        item.getCategoryName(),
                        item.getCost(),
                        item.getWholesalePrice(),
                        item.getRetailPrice(),
                        item.getLabelPrice(),
                        item.getCreditPrice(),
                        item.getStatus(),
                        item.getImagePath(),
                        item.getDate() != null ? simpleDateFormat.format(item.getDate()) : "",
                        "Update",
                        "Delete"
                };
                tableModel.addRow(row);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading data: " + e.getMessage());
        }
    }

    public void searchItems() {
        String keyword = txtSearch.getText().trim().toLowerCase();
        String selectedCategory = cmbCategory.getSelectedItem().toString();
        boolean allCategories = selectedCategory.equalsIgnoreCase("All Categories");

        tableModel.setRowCount(0);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");

        for (Item item : itemList) {
            boolean matchesKeyword = keyword.isEmpty() ||
                    item.getItemName().toLowerCase().contains(keyword) ||
                    item.getItemCode().toLowerCase().contains(keyword);

            boolean matchesCategory = allCategories || item.getCategoryName().equalsIgnoreCase(selectedCategory);

            if (matchesKeyword && matchesCategory) {
                tableModel.addRow(new Object[]{
                        item.getItemCode(),
                        item.getItemName(),
                        item.getCategoryName(),
                        item.getCost(),
                        item.getWholesalePrice(),
                        item.getRetailPrice(),
                        item.getLabelPrice(),
                        item.getCreditPrice(),
                        item.getStatus(),
                        item.getImagePath(),
                        item.getDate() != null ? sdf.format(item.getDate()) : "",
                        "Update",
                        "Delete"
                });
            }
        }
    }




    class ButtonRenderer extends JButton implements TableCellRenderer {
        private final String type;

        public ButtonRenderer(String type) {
            this.type = type;
            setOpaque(true);
            setFont(new Font("Arial", Font.BOLD, 12));
            setFocusPainted(false);

            if ("Update".equals(type)) {
                setBackground(new Color(9, 82, 52)); // green
                setForeground(Color.WHITE);
            } else if ("Delete".equals(type)) {
                setBackground(new Color(102, 5, 14)); // red
                setForeground(Color.WHITE);
            }
        }


        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus,
                                                       int row, int column) {
            setText(type);
            return this;
        }
    }


    class ButtonEditor extends DefaultCellEditor {
        protected JButton button;
        private String type;

        public ButtonEditor(String type) {
            super(new JCheckBox());
            this.type = type;
            button = new JButton();
            button.setOpaque(true);
            button.setFont(new Font("Arial", Font.BOLD, 12));
            button.setFocusPainted(false);

            if ("Update".equals(type)) {
                button.setBackground(new Color(40, 167, 69));
                button.setForeground(Color.WHITE);
            } else if ("Delete".equals(type)) {
                button.setBackground(new Color(220, 53, 69));
                button.setForeground(Color.WHITE);
            }

            button.addActionListener(e -> {
                fireEditingStopped();
                int selectedRow = itemTable.getSelectedRow();
                if (selectedRow >= 0) {
                    String code = itemTable.getValueAt(selectedRow, 0).toString();
                    if ("Update".equals(type)) {
                        try {
                            ItemDAO dao = new ItemDAO();
                            Item selectedItem = dao.findByCode(code);

                            AddItemPanel addPanel = new AddItemPanel();
                            addPanel.setItemData(selectedItem);

                            JFrame frame = new JFrame("Update Item");
                            addPanel.setParentFrame(frame);
                            frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
                            frame.getContentPane().add(addPanel);
                            frame.pack();
                            frame.setLocationRelativeTo(null);
                            frame.setVisible(true);

                            frame.addWindowListener(new java.awt.event.WindowAdapter() {
                                @Override
                                public void windowClosed(java.awt.event.WindowEvent e) {
                                    loadTableData();
                                }
                            });

                        } catch (SQLException ex) {
                            JOptionPane.showMessageDialog(null, "Error fetching item: " + ex.getMessage());
                        }
                    } else if ("Delete".equals(type)) {
                        int confirm = JOptionPane.showConfirmDialog(
                                null,
                                "Are you sure you want to delete item: " + code + "?",
                                "Confirm Delete",
                                JOptionPane.YES_NO_OPTION
                        );
                        if (confirm == JOptionPane.YES_OPTION) {
                            try {
                                ItemDAO dao = new ItemDAO();
                                dao.softDeleteByCode(code);
                                JOptionPane.showMessageDialog(null, "Item deleted successfully!");
                                loadTableData();
                            } catch (SQLException ex) {
                                System.out.println(ex.getMessage());
                                JOptionPane.showMessageDialog(null, "Error deleting: " + ex.getMessage());
                            }
                        }
                    }
                }
            });
        }

        @Override
        public Component getTableCellEditorComponent(JTable table, Object value,
                                                     boolean isSelected, int row, int column) {
            button.setText(type);
            return button;
        }

        @Override
        public Object getCellEditorValue() {
            return type;
        }
    }
}

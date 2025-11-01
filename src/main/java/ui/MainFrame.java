package ui;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;

public class MainFrame extends JFrame {
    private JPanel leftPanel,rightPanel,topRightPanel,centerPanel,loginPanel;
    private CardLayout cardLayout;
    private JButton btnViewItems,btnLogout, btnAddItem, btnCreateInvoice, btnInvoiceHistory;
    private ViewItemsPanel viewItemsPanel;
    private AddItemPanel addItemPanel;

    public MainFrame() {
        setTitle("Invoice Managment System");
        setSize(1400, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        setLayout(new BorderLayout());
        Image icon = Toolkit.getDefaultToolkit().getImage("images/app_icon.png");
        setIconImage(icon);

        // Initially show login panel
        loginPanel = new LoginPanel(this::showMainContent);
        add(loginPanel, BorderLayout.CENTER);
        //showMainContent();
        setVisible(true);
    }
public void showMainContent(){
        remove(loginPanel);

        //Left Panel(Navigations Button)
        leftPanel = new JPanel() {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g.create();
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.5f));
            g2d.setColor(new Color(25, 25, 25));
            g2d.fillRect(0, 0, getWidth(), getHeight());
            g2d.dispose();
        }
    };
        leftPanel.setPreferredSize(new Dimension(250, getHeight()));
        leftPanel.setBackground(new Color(30,144,255));
        leftPanel.setLayout(new BoxLayout(leftPanel,BoxLayout.Y_AXIS));
        leftPanel.setBorder(BorderFactory.createEmptyBorder(40,20,40,20));

        JLabel lblMenu = new JLabel("Dashboard", SwingConstants.CENTER);
        lblMenu.setFont(new Font("Arial", Font.BOLD, 22));
        lblMenu.setForeground(Color.WHITE);
        lblMenu.setAlignmentX(Component.CENTER_ALIGNMENT);
        leftPanel.add(lblMenu);
        leftPanel.add(Box.createVerticalStrut(40));

        btnViewItems = createNavButton("View Items");
        btnAddItem = createNavButton("Add Item");
        btnCreateInvoice = createNavButton("Create Invoice");
        btnInvoiceHistory = createNavButton("Invoice History");

        leftPanel.add(btnViewItems);
        leftPanel.add(Box.createVerticalStrut(25));
        leftPanel.add(btnAddItem);
        leftPanel.add(Box.createVerticalStrut(25));
        leftPanel.add(btnCreateInvoice);
        leftPanel.add(Box.createVerticalStrut(25));
        leftPanel.add(btnInvoiceHistory);
        leftPanel.add(Box.createVerticalGlue());

        add(leftPanel,BorderLayout.WEST);

        // Right Panel (Table + Search)
        rightPanel = new JPanel(new BorderLayout());
        rightPanel.setBackground(Color.WHITE);

        // --- Top panel (Search + Logout) ---
        topRightPanel = new JPanel(new BorderLayout());
        topRightPanel.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
        topRightPanel.setBackground(new Color(235,235,235));
        topRightPanel.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, new Color(200, 200, 200)));

        JLabel lblUser = new JLabel("User : "); // +LoginPanel.loggedInUser.getName()
        lblUser.setFont(new Font("Arial", Font.BOLD, 16));
        lblUser.setForeground(Color.BLACK);
        JPanel userPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        userPanel.setBackground(new Color(235,235,235));
        userPanel.add(lblUser);

        // create logout section (right side of top bar)
        JPanel logoutPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        btnLogout = new JButton("Logout");;
        btnLogout.setBackground(Color.WHITE);
        btnLogout.setForeground(Color.BLACK);
        btnLogout.setBorder(BorderFactory.createLineBorder(new Color(220, 53, 69), 2));
        btnLogout.setPreferredSize(new Dimension(120, 40));
        btnLogout.setFocusPainted(false);
        btnLogout.setFont(new Font("Arial", Font.BOLD, 14));
        logoutPanel.add(btnLogout);

        //combine both into topRightPanel
        topRightPanel.add(userPanel,BorderLayout.WEST);
        topRightPanel.add(logoutPanel, BorderLayout.EAST);
        // add this top panel to right panel (top)
        rightPanel.add(topRightPanel, BorderLayout.NORTH);

        //----center panel(card layout)-------------
        cardLayout = new CardLayout();
        centerPanel = new JPanel(cardLayout);
        centerPanel.setBackground(Color.WHITE);

        // view items panel (default)
         viewItemsPanel = new ViewItemsPanel();
        // Add Item Panel
         addItemPanel = new AddItemPanel();
        // --- Create Invoice Panel
        JPanel createInvoicePanel = new CreateInvoicePanel();
        // --- Invoice History Panel
        JPanel InvoiceHistoryPanel = new InvoiceHistoryPanel();

        centerPanel.add(viewItemsPanel, "viewItemsPanel");
        centerPanel.add(addItemPanel, "addItemPanel");
        centerPanel.add(createInvoicePanel, "createInvoicePanel");
        centerPanel.add(InvoiceHistoryPanel, "invoiceHistoryPanel");

        rightPanel.add(centerPanel, BorderLayout.CENTER);
        add(rightPanel, BorderLayout.CENTER);

        // Button Actions
        btnViewItems.addActionListener(e -> {
            showPanel("viewItemsPanel", btnViewItems);
            viewItemsPanel.loadTableData();
        });
        btnAddItem.addActionListener(e -> showPanel("addItemPanel", btnAddItem));
        btnCreateInvoice.addActionListener(e -> showPanel("createInvoicePanel", btnCreateInvoice));
        btnInvoiceHistory.addActionListener(e -> showPanel("invoiceHistoryPanel", btnInvoiceHistory));
        btnLogout.addActionListener(e -> logoutAction());
        showPanel("viewItemsPanel", btnViewItems);
        viewItemsPanel.loadTableData();

        revalidate();
        repaint();
        setVisible(true);
    }

    private void logoutAction() {
        // Remove all main panels
        remove(leftPanel);
        remove(rightPanel);

        // Show login panel again
        loginPanel = new LoginPanel(this::showMainContent);
        add(loginPanel, BorderLayout.CENTER);

        revalidate();
        repaint();
    }

    private JButton createNavButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 18));
        button.setFocusPainted(false);
        button.setBackground(new Color(70, 130, 180));
        button.setForeground(Color.WHITE);
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setMaximumSize(new Dimension(200, 50));
        return button;
    }

    private void showPanel(String panelName, JButton activeButton){
        cardLayout.show(centerPanel,panelName);

        btnViewItems.setBackground(new Color(70, 130, 180));
        btnAddItem.setBackground(new Color(70, 130, 180));
        btnCreateInvoice.setBackground(new Color(70, 130, 180));
        btnInvoiceHistory.setBackground(new Color(70, 130, 180));

        btnViewItems.setEnabled(true);
        btnAddItem.setEnabled(true);
        btnCreateInvoice.setEnabled(true);
        btnInvoiceHistory.setEnabled(true);

        activeButton.setBackground(new Color(100, 149, 237)); // lighter blue
        activeButton.setEnabled(false);
    }

}

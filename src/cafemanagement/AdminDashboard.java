package cafemanagement;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

public class AdminDashboard extends JFrame {
    private String adminUser;
    private JLabel todaySalesLbl, totalOrdersLbl, avgOrderLbl;
    private DefaultTableModel ordersModel, menuModel, staffModel;
    private JTable ordersTable, menuTable, staffTable;

    private static final Color BG       = new Color(14,9,4);
    private static final Color NAV_BG   = new Color(20,12,4);
    private static final Color CARD_BG  = new Color(24,15,6);
    private static final Color GOLD     = new Color(212,175,95);
    private static final Color GOLD_L   = new Color(240,210,140);
    private static final Color GOLD_D   = new Color(130,100,45);
    private static final Color CREAM    = new Color(255,248,225);
    private static final Color MUTED    = new Color(150,125,80);
    private static final Color DIVIDER  = new Color(50,34,14);
    private static final Color GREEN    = new Color(70,160,90);
    private static final Color RED      = new Color(170,50,40);
    private static final Color ORANGE   = new Color(190,110,35);
    private static final Color ROW_EVEN = new Color(20,13,5);
    private static final Color ROW_ODD  = new Color(28,18,7);

    public AdminDashboard(String adminUser) {
        this.adminUser = adminUser;
        setupWindow();
        buildUI();
        loadAllData();
    }

    private void setupWindow() {
        setTitle("Golden Brew — Admin Dashboard");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setExtendedState(MAXIMIZED_BOTH);
        setMinimumSize(new Dimension(1100,700));
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BG);
        root.add(buildNav(), BorderLayout.NORTH);

        // Init all table models BEFORE building tabs
        String[] oCols = {"Order #","Staff","Date & Time","Total","Method"};
        ordersModel = new DefaultTableModel(oCols,0){ public boolean isCellEditable(int r,int c){return false;} };
        ordersTable = styledTable(ordersModel);

        String[] mCols = {"ID","Item Name","Category","Price (Rs.)","Active"};
        menuModel = new DefaultTableModel(mCols,0){ public boolean isCellEditable(int r,int c){return false;} };
        menuTable = styledTable(menuModel);

        String[] sCols = {"ID","Username","Role","Created At"};
        staffModel = new DefaultTableModel(sCols,0){ public boolean isCellEditable(int r,int c){return false;} };
        staffTable = styledTable(staffModel);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Georgia",Font.BOLD,13));
        tabs.setBackground(NAV_BG); tabs.setForeground(GOLD_D);
        tabs.addTab("  \uD83D\uDCCA  Dashboard  ", buildDashboardTab());
        tabs.addTab("  \uD83D\uDCCB  Orders  ",    buildOrdersTab());
        tabs.addTab("  \uD83C\uDF7D  Menu  ",       buildMenuTab());
        tabs.addTab("  \uD83D\uDC64  Staff  ",      buildStaffTab());

        root.add(tabs, BorderLayout.CENTER);
        setContentPane(root);
    }

    // ── Nav ───────────────────────────────────────────────────────────────
    private JPanel buildNav() {
        JPanel nav = new JPanel(new BorderLayout());
        nav.setBackground(NAV_BG);
        nav.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0,0,1,0,DIVIDER),
            BorderFactory.createEmptyBorder(12,24,12,24)));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT,12,0)); left.setOpaque(false);
        JLabel icon = new JLabel("\u2615"); icon.setFont(new Font("Segoe UI Emoji",Font.PLAIN,24)); icon.setForeground(GOLD);
        JLabel title = new JLabel("GOLDEN BREW  —  ADMIN DASHBOARD"); title.setFont(new Font("Georgia",Font.BOLD,18)); title.setForeground(GOLD);
        left.add(icon); left.add(title);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT,10,0)); right.setOpaque(false);
        JLabel user = new JLabel("\uD83D\uDC51  "+adminUser.toUpperCase()); user.setFont(new Font("Georgia",Font.PLAIN,13)); user.setForeground(GOLD_D);
        JButton goMenu  = navBtn("Go to Menu",GREEN);  goMenu.addActionListener(e -> { dispose(); new MenuFrame(adminUser).setVisible(true); });
        JButton refresh = navBtn("Refresh",ORANGE);    refresh.addActionListener(e -> loadAllData());
        JButton logout  = navBtn("Logout",RED);        logout.addActionListener(e -> { if(confirm("Logout?")){ dispose(); new LoginFrame().setVisible(true); }});
        right.add(user); right.add(goMenu); right.add(refresh); right.add(logout);

        nav.add(left,BorderLayout.WEST); nav.add(right,BorderLayout.EAST);
        return nav;
    }

    // ── Dashboard Tab ─────────────────────────────────────────────────────
    private JPanel buildDashboardTab() {
        JPanel p = new JPanel(new BorderLayout(0,20));
        p.setBackground(BG); p.setBorder(BorderFactory.createEmptyBorder(24,24,24,24));

        JPanel cards = new JPanel(new GridLayout(1,3,16,0)); cards.setOpaque(false);
        todaySalesLbl  = statVal(); totalOrdersLbl = statVal(); avgOrderLbl = statVal();
        cards.add(statCard("\uD83D\uDCB0  Today's Revenue",  todaySalesLbl,  GREEN));
        cards.add(statCard("\uD83D\uDCCB  Orders Today",     totalOrdersLbl, GOLD));
        cards.add(statCard("\uD83D\uDCC8  Avg Order Value",  avgOrderLbl,    ORANGE));
        p.add(cards, BorderLayout.NORTH);

        JPanel bottom = new JPanel(new BorderLayout(0,8)); bottom.setOpaque(false);
        JLabel t = new JLabel("  Recent Transactions"); t.setFont(new Font("Georgia",Font.BOLD,14)); t.setForeground(GOLD);
        bottom.add(t, BorderLayout.NORTH);
        bottom.add(styledScroll(ordersTable), BorderLayout.CENTER);
        p.add(bottom, BorderLayout.CENTER);
        return p;
    }

    private JPanel statCard(String title, JLabel val, Color accent) {
        JPanel c = new JPanel(new BorderLayout(0,10)); c.setBackground(CARD_BG);
        c.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0,4,0,0,accent),
            BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(DIVIDER,1),BorderFactory.createEmptyBorder(20,20,20,20))));
        JLabel t = new JLabel(title); t.setFont(new Font("Georgia",Font.PLAIN,12)); t.setForeground(MUTED);
        c.add(t,BorderLayout.NORTH); c.add(val,BorderLayout.CENTER); return c;
    }
    private JLabel statVal() {
        JLabel l = new JLabel("—",SwingConstants.LEFT); l.setFont(new Font("Georgia",Font.BOLD,28)); l.setForeground(GOLD); return l;
    }

    // ── Orders Tab ────────────────────────────────────────────────────────
    private JPanel buildOrdersTab() {
        JPanel p = new JPanel(new BorderLayout(0,10)); p.setBackground(BG); p.setBorder(BorderFactory.createEmptyBorder(16,20,16,20));
        p.add(sectionTitle("Recent Orders (Last 50)"), BorderLayout.NORTH);
        p.add(styledScroll(ordersTable), BorderLayout.CENTER);
        return p;
    }

    // ── Menu Tab ──────────────────────────────────────────────────────────
    private JPanel buildMenuTab() {
        JPanel p = new JPanel(new BorderLayout(0,10)); p.setBackground(BG); p.setBorder(BorderFactory.createEmptyBorder(16,20,16,20));
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT,10,0)); toolbar.setOpaque(false);
        toolbar.add(sectionTitle("Menu Items")); toolbar.add(Box.createHorizontalStrut(16));
        JButton add  = toolBtn("+ Add Item",GREEN);
        JButton edit = toolBtn("✎ Edit",ORANGE);
        JButton tog  = toolBtn("⏻ Toggle Active",RED);
        add.addActionListener(e -> addMenuItem());
        edit.addActionListener(e -> editMenuItem());
        tog.addActionListener(e -> toggleMenuItem());
        toolbar.add(add); toolbar.add(edit); toolbar.add(tog);
        p.add(toolbar, BorderLayout.NORTH);
        p.add(styledScroll(menuTable), BorderLayout.CENTER);
        return p;
    }

    // ── Staff Tab ─────────────────────────────────────────────────────────
    private JPanel buildStaffTab() {
        JPanel p = new JPanel(new BorderLayout(0,10)); p.setBackground(BG); p.setBorder(BorderFactory.createEmptyBorder(16,20,16,20));
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT,10,0)); toolbar.setOpaque(false);
        toolbar.add(sectionTitle("Staff Accounts")); toolbar.add(Box.createHorizontalStrut(16));
        JButton add = toolBtn("+ Add Staff",GREEN);
        JButton del = toolBtn("✖ Remove",RED);
        JButton pwd = toolBtn("\uD83D\uDD12 Change Password",ORANGE);
        add.addActionListener(e -> addStaff());
        del.addActionListener(e -> deleteStaff());
        pwd.addActionListener(e -> changePassword());
        toolbar.add(add); toolbar.add(del); toolbar.add(pwd);
        p.add(toolbar, BorderLayout.NORTH);
        p.add(styledScroll(staffTable), BorderLayout.CENTER);
        return p;
    }

    // ── Load Data ─────────────────────────────────────────────────────────
    private void loadAllData() {
        new Thread(() -> {
            double sales  = DatabaseHelper.getTodaysTotalSales();
            int    count  = DatabaseHelper.getTodaysOrderCount();
            double avg    = count > 0 ? sales/count : 0;
            List<String[]> orders = DatabaseHelper.getRecentOrders();
            List<String[]> menu   = DatabaseHelper.getAllMenuItemsAdmin();
            List<String[]> staff  = DatabaseHelper.getAllStaff();
            SwingUtilities.invokeLater(() -> {
                todaySalesLbl.setText(String.format("Rs. %.2f",sales));
                totalOrdersLbl.setText(String.valueOf(count));
                avgOrderLbl.setText(String.format("Rs. %.2f",avg));
                ordersModel.setRowCount(0); for(String[] r:orders) ordersModel.addRow(r);
                menuModel.setRowCount(0);   for(String[] r:menu)   menuModel.addRow(r);
                staffModel.setRowCount(0);  for(String[] r:staff)  staffModel.addRow(r);
            });
        }).start();
    }

    // ── Menu Actions ──────────────────────────────────────────────────────
    private void addMenuItem() {
        JTextField name=df(), price=df();
        JComboBox<String> cat=dc(new String[]{"Hot Drinks","Cold Drinks","Food","Snacks"});
        JPanel form=dlgForm(new String[]{"Item Name:","Category:","Price (Rs.):"},new JComponent[]{name,cat,price});
        if(JOptionPane.showConfirmDialog(this,form,"Add Menu Item",JOptionPane.OK_CANCEL_OPTION,JOptionPane.PLAIN_MESSAGE)==JOptionPane.OK_OPTION){
            try{
                String n=name.getText().trim(); if(n.isEmpty()){msg("Name cannot be empty.");return;}
                double pr=Double.parseDouble(price.getText().trim());
                if(DatabaseHelper.addMenuItem(n,(String)cat.getSelectedItem(),pr)){msg("'"+n+"' added!");loadAllData();}
                else msg("Failed to add item.");
            }catch(NumberFormatException ex){msg("Invalid price.");}
        }
    }

    private void editMenuItem() {
        int row=menuTable.getSelectedRow();
        if(row<0){msg("Select an item to edit.");return;}
        int id=Integer.parseInt(menuModel.getValueAt(row,0).toString());
        JTextField name=df(); name.setText(menuModel.getValueAt(row,1).toString());
        JTextField price=df(); price.setText(menuModel.getValueAt(row,3).toString());
        JComboBox<String> cat=dc(new String[]{"Hot Drinks","Cold Drinks","Food","Snacks"});
        cat.setSelectedItem(menuModel.getValueAt(row,2).toString());
        JPanel form=dlgForm(new String[]{"Item Name:","Category:","Price (Rs.):"},new JComponent[]{name,cat,price});
        if(JOptionPane.showConfirmDialog(this,form,"Edit Item",JOptionPane.OK_CANCEL_OPTION,JOptionPane.PLAIN_MESSAGE)==JOptionPane.OK_OPTION){
            try{
                if(DatabaseHelper.updateMenuItem(id,name.getText().trim(),(String)cat.getSelectedItem(),Double.parseDouble(price.getText().trim()))){ msg("Item updated!"); loadAllData(); }
            }catch(NumberFormatException ex){msg("Invalid price.");}
        }
    }

    private void toggleMenuItem() {
        int row=menuTable.getSelectedRow();
        if(row<0){msg("Select an item.");return;}
        int id=Integer.parseInt(menuModel.getValueAt(row,0).toString());
        String name=menuModel.getValueAt(row,1).toString();
        boolean active=menuModel.getValueAt(row,4).toString().equalsIgnoreCase("YES");
        if(confirm("Are you sure you want to "+(active?"disable":"enable")+" '"+name+"'?"))
            if(DatabaseHelper.setMenuItemActive(id,!active)) loadAllData();
    }

    // ── Staff Actions ─────────────────────────────────────────────────────
    private void addStaff() {
        JTextField u=df(), pw=df();
        JComboBox<String> role=dc(new String[]{"staff","admin"});
        JPanel form=dlgForm(new String[]{"Username:","Password:","Role:"},new JComponent[]{u,pw,role});
        if(JOptionPane.showConfirmDialog(this,form,"Add Staff",JOptionPane.OK_CANCEL_OPTION,JOptionPane.PLAIN_MESSAGE)==JOptionPane.OK_OPTION){
            String un=u.getText().trim(), pass=pw.getText().trim(), r=(String)role.getSelectedItem();
            if(un.isEmpty()||pass.isEmpty()){msg("Fill all fields.");return;}
            if(DatabaseHelper.addUser(un,pass,r)){msg(un+" added!"); loadAllData();}
            else msg("Failed — username may already exist.");
        }
    }

    private void deleteStaff() {
        int row=staffTable.getSelectedRow();
        if(row<0){msg("Select a staff member.");return;}
        int id=Integer.parseInt(staffModel.getValueAt(row,0).toString());
        String uname=staffModel.getValueAt(row,1).toString();
        if(uname.equalsIgnoreCase(adminUser)){msg("You cannot delete your own account!");return;}
        if(confirm("Delete user '"+uname+"'? This cannot be undone."))
            if(DatabaseHelper.deleteUser(id)) loadAllData();
    }

    private void changePassword() {
        int row=staffTable.getSelectedRow();
        if(row<0){msg("Select a staff member.");return;}
        int id=Integer.parseInt(staffModel.getValueAt(row,0).toString());
        String uname=staffModel.getValueAt(row,1).toString();
        JTextField pw=df();
        JPanel form=dlgForm(new String[]{"New Password for "+uname+":"},new JComponent[]{pw});
        if(JOptionPane.showConfirmDialog(this,form,"Change Password",JOptionPane.OK_CANCEL_OPTION,JOptionPane.PLAIN_MESSAGE)==JOptionPane.OK_OPTION){
            String p=pw.getText().trim();
            if(p.isEmpty()){msg("Password cannot be empty.");return;}
            if(DatabaseHelper.updatePassword(id,p)) msg("Password updated!");
        }
    }

    // ── UI Helpers ────────────────────────────────────────────────────────
    private JTable styledTable(DefaultTableModel m) {
        JTable t=new JTable(m);
        t.setFont(new Font("Georgia",Font.PLAIN,13));
        t.setForeground(CREAM); t.setBackground(ROW_EVEN);
        t.setSelectionBackground(new Color(80,58,25)); t.setSelectionForeground(GOLD);
        t.setRowHeight(34); t.setGridColor(DIVIDER); t.setShowGrid(true);
        t.getTableHeader().setFont(new Font("Georgia",Font.BOLD,12));
        t.getTableHeader().setBackground(new Color(28,18,6));
        t.getTableHeader().setForeground(GOLD_D);
        t.getTableHeader().setBorder(BorderFactory.createMatteBorder(0,0,1,0,DIVIDER));
        t.setDefaultRenderer(Object.class, new DefaultTableCellRenderer(){
            public Component getTableCellRendererComponent(JTable tbl,Object v,boolean s,boolean f,int r,int c){
                super.getTableCellRendererComponent(tbl,v,s,f,r,c);
                if(!s){setBackground(r%2==0?ROW_EVEN:ROW_ODD);setForeground(CREAM);}
                else{setBackground(new Color(80,58,25));setForeground(GOLD);}
                setBorder(BorderFactory.createEmptyBorder(0,10,0,10));
                return this;
            }
        });
        return t;
    }
    private JScrollPane styledScroll(JTable t){
        JScrollPane s=new JScrollPane(t); s.setBorder(BorderFactory.createLineBorder(DIVIDER,1));
        s.getViewport().setBackground(ROW_EVEN); return s;
    }
    private JButton navBtn(String t,Color c){
        JButton b=new JButton(t); b.setFont(new Font("Georgia",Font.BOLD,12));
        b.setBackground(new Color(28,18,8)); b.setForeground(MUTED); b.setOpaque(true);
        b.setBorder(BorderFactory.createLineBorder(c,1)); b.setFocusPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR)); b.setPreferredSize(new Dimension(130,30));
        b.addMouseListener(new MouseAdapter(){
            public void mouseEntered(MouseEvent e){b.setBackground(c);b.setForeground(CREAM);}
            public void mouseExited(MouseEvent e){b.setBackground(new Color(28,18,8));b.setForeground(MUTED);}
        });
        return b;
    }
    private JButton toolBtn(String t,Color c){
        JButton b=new JButton(t); b.setFont(new Font("Georgia",Font.BOLD,12));
        b.setBackground(c); b.setForeground(new Color(14,9,4)); b.setOpaque(true);
        b.setBorderPainted(false); b.setFocusPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR)); b.setPreferredSize(new Dimension(160,32));
        b.addMouseListener(new MouseAdapter(){
            public void mouseEntered(MouseEvent e){b.setBackground(c.brighter());}
            public void mouseExited(MouseEvent e){b.setBackground(c);}
        });
        return b;
    }
    private JLabel sectionTitle(String t){JLabel l=new JLabel("  "+t);l.setFont(new Font("Georgia",Font.BOLD,15));l.setForeground(GOLD);return l;}
    private JTextField df(){
        JTextField f=new JTextField(20); f.setFont(new Font("Georgia",Font.PLAIN,14));
        f.setBackground(new Color(28,18,8)); f.setForeground(CREAM); f.setCaretColor(GOLD);
        f.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(70,50,20),1),BorderFactory.createEmptyBorder(6,10,6,10)));
        return f;
    }
    private JComboBox<String> dc(String[] items){
        JComboBox<String> c=new JComboBox<>(items);
        c.setBackground(new Color(28,18,8)); c.setForeground(CREAM); c.setFont(new Font("Georgia",Font.PLAIN,14));
        return c;
    }
    private JPanel dlgForm(String[] labels,JComponent[] fields){
        JPanel p=new JPanel(new GridLayout(labels.length,2,10,10));
        p.setBackground(new Color(22,14,5)); p.setBorder(BorderFactory.createEmptyBorder(14,14,14,14));
        for(int i=0;i<labels.length;i++){
            JLabel l=new JLabel(labels[i]); l.setFont(new Font("Georgia",Font.BOLD,13)); l.setForeground(MUTED);
            p.add(l); p.add(fields[i]);
        }
        return p;
    }
    private void msg(String m){JOptionPane.showMessageDialog(this,m,"Info",JOptionPane.INFORMATION_MESSAGE);}
    private boolean confirm(String m){return JOptionPane.showConfirmDialog(this,m,"Confirm",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION;}
}

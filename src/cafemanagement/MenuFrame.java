package cafemanagement;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.awt.print.*;
import java.util.ArrayList;
import java.util.List;

public class MenuFrame extends JFrame {
    private String loggedInUser;
    private List<OrderItem> orderList = new ArrayList<>();
    private DefaultListModel<String> orderListModel = new DefaultListModel<>();
    private JList<String> orderJList;
    private JLabel totalLabel, itemCountLabel;
    private String[][] HOT_DRINKS, COLD_DRINKS, FOOD, SNACKS;

    private static final Color BG      = new Color(14,9,4);
    private static final Color NAV_BG  = new Color(20,12,4);
    private static final Color GOLD    = new Color(212,175,95);
    private static final Color GOLD_L  = new Color(240,210,140);
    private static final Color GOLD_D  = new Color(130,100,45);
    private static final Color CREAM   = new Color(255,248,225);
    private static final Color MUTED   = new Color(150,125,80);
    private static final Color DIVIDER = new Color(50,34,14);
    private static final Color GREEN   = new Color(70,160,90);
    private static final Color GREEN_L = new Color(90,190,110);
    private static final Color RED     = new Color(170,50,40);
    private static final Color ORANGE  = new Color(190,110,35);
    private static final Color SIDE_BG = new Color(16,10,4);
    private static final Color R_EVEN  = new Color(20,13,5);
    private static final Color R_ODD   = new Color(28,18,7);

    private static final String[][] HOT_DEF  = {{"Espresso","120"},{"Cappuccino","150"},{"Latte","160"},{"Americano","130"},{"Flat White","170"},{"Hot Chocolate","140"},{"Masala Chai","80"},{"Green Tea","90"}};
    private static final String[][] COLD_DEF = {{"Iced Latte","180"},{"Cold Brew","190"},{"Frappe","200"},{"Iced Mocha","210"},{"Lemonade","100"},{"Mango Smoothie","160"},{"Strawberry Shake","170"},{"Virgin Mojito","130"}};
    private static final String[][] FOOD_DEF = {{"Club Sandwich","220"},{"Panini","200"},{"Veggie Wrap","180"},{"Chicken Burger","250"},{"Caesar Salad","190"},{"Pasta Arrabbiata","280"},{"Avocado Toast","240"},{"Omelette Plate","200"}};
    private static final String[][] SNCK_DEF = {{"Croissant","110"},{"Blueberry Muffin","130"},{"Chocolate Cake","160"},{"Cheesecake Slice","180"},{"Cookie","60"},{"Brownie","120"},{"French Fries","150"},{"Garlic Bread","90"}};

    public MenuFrame(String username) {
        this.loggedInUser = username;
        loadMenu();
        setupWindow();
        buildUI();
    }

    private void loadMenu() {
        try {
            String[][] h=DatabaseHelper.getMenuByCategory("Hot Drinks"),c=DatabaseHelper.getMenuByCategory("Cold Drinks"),f=DatabaseHelper.getMenuByCategory("Food"),s=DatabaseHelper.getMenuByCategory("Snacks");
            HOT_DRINKS=h.length>0?h:HOT_DEF; COLD_DRINKS=c.length>0?c:COLD_DEF; FOOD=f.length>0?f:FOOD_DEF; SNACKS=s.length>0?s:SNCK_DEF;
        } catch(Exception e) { HOT_DRINKS=HOT_DEF; COLD_DRINKS=COLD_DEF; FOOD=FOOD_DEF; SNACKS=SNCK_DEF; }
    }

    private void setupWindow() {
        setTitle("Golden Brew — Menu");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setExtendedState(MAXIMIZED_BOTH);
        setMinimumSize(new Dimension(900,600));
    }

    private void buildUI() {
        BufferedImage bg = CafeResources.getBackground();
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BG);
        root.add(buildNav(bg), BorderLayout.NORTH);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, buildMenuPanel(bg), buildOrderPanel());
        split.setResizeWeight(0.70); split.setDividerSize(2); split.setBorder(null); split.setBackground(DIVIDER);
        addComponentListener(new ComponentAdapter(){ public void componentResized(ComponentEvent e){ split.setDividerLocation(0.70); }});

        root.add(split, BorderLayout.CENTER);
        setContentPane(root);
    }

    private JPanel buildNav(BufferedImage bg) {
        JPanel nav = new JPanel(new BorderLayout()) {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if(bg!=null){ Graphics2D g2=(Graphics2D)g.create(); g2.drawImage(bg,0,-(bg.getHeight()/4),getWidth(),bg.getHeight(),this); g2.setColor(new Color(0,0,0,190)); g2.fillRect(0,0,getWidth(),getHeight()); g2.dispose(); }
            }
        };
        nav.setBackground(NAV_BG);
        nav.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0,0,1,0,DIVIDER),BorderFactory.createEmptyBorder(12,24,12,24)));

        JPanel left=new JPanel(new FlowLayout(FlowLayout.LEFT,12,0)); left.setOpaque(false);
        JLabel icon=new JLabel("\u2615"); icon.setFont(new Font("Segoe UI Emoji",Font.PLAIN,26)); icon.setForeground(GOLD);
        JLabel title=new JLabel("GOLDEN BREW  —  MENU"); title.setFont(new Font("Georgia",Font.BOLD,19)); title.setForeground(GOLD);
        left.add(icon); left.add(title);

        JPanel right=new JPanel(new FlowLayout(FlowLayout.RIGHT,10,0)); right.setOpaque(false);
        JLabel user=new JLabel("\uD83D\uDC64  "+loggedInUser.toUpperCase()); user.setFont(new Font("Georgia",Font.PLAIN,13)); user.setForeground(GOLD_D);
        JButton logout=navBtn("Logout",RED); logout.addActionListener(e->{ if(JOptionPane.showConfirmDialog(this,"Logout?","Logout",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION){ orderList.clear(); dispose(); new LoginFrame().setVisible(true); }});
        right.add(user); right.add(logout);
        nav.add(left,BorderLayout.WEST); nav.add(right,BorderLayout.EAST);
        return nav;
    }

    private JPanel buildMenuPanel(BufferedImage bg) {
        JPanel panel = new JPanel(new BorderLayout()); panel.setBackground(BG);
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Georgia",Font.BOLD,13)); tabs.setBackground(new Color(22,14,5)); tabs.setForeground(GOLD_D);
        tabs.addTab("\u2615  Hot Drinks",       buildCategory(HOT_DRINKS));
        tabs.addTab("\uD83E\uDDCA  Cold Drinks", buildCategory(COLD_DRINKS));
        tabs.addTab("\uD83C\uDF7D  Food",        buildCategory(FOOD));
        tabs.addTab("\uD83C\uDF69  Snacks",      buildCategory(SNACKS));
        panel.add(tabs, BorderLayout.CENTER);
        JLabel help=new JLabel("   Set quantity then click  \u2795  Add to Order");
        help.setFont(new Font("Georgia",Font.ITALIC,12)); help.setForeground(MUTED);
        help.setBackground(new Color(16,10,4)); help.setOpaque(true); help.setBorder(BorderFactory.createEmptyBorder(6,16,6,16));
        panel.add(help, BorderLayout.SOUTH);
        return panel;
    }

    private JScrollPane buildCategory(String[][] items) {
        JPanel grid=new JPanel(new GridLayout(0,1,0,0)); grid.setBackground(BG);
        JPanel header=new JPanel(new GridLayout(1,4,0,0)); header.setBackground(new Color(30,20,8));
        header.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0,0,1,0,DIVIDER),BorderFactory.createEmptyBorder(10,18,10,18)));
        for(String h:new String[]{"ITEM NAME","PRICE (Rs.)","QTY","ACTION"}) header.add(hdrLabel(h));
        grid.add(header);
        for(int i=0;i<items.length;i++){
            final String name=items[i][0]; final double price=Double.parseDouble(items[i][1]);
            JPanel row=new JPanel(new GridLayout(1,4,0,0)); row.setBackground(i%2==0?R_EVEN:R_ODD);
            row.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0,0,1,0,DIVIDER),BorderFactory.createEmptyBorder(9,18,9,18)));
            JLabel nl=new JLabel(name); nl.setFont(new Font("Georgia",Font.PLAIN,13)); nl.setForeground(CREAM);
            JLabel pl=new JLabel("Rs. "+items[i][1]); pl.setFont(new Font("Georgia",Font.BOLD,13)); pl.setForeground(GREEN);
            SpinnerNumberModel sm=new SpinnerNumberModel(1,1,20,1); JSpinner sp=new JSpinner(sm);
            sp.setFont(new Font("Georgia",Font.PLAIN,13)); sp.setBackground(new Color(22,14,6)); sp.setForeground(CREAM);
            JComponent ed=sp.getEditor(); if(ed instanceof JSpinner.DefaultEditor){JTextField tf=((JSpinner.DefaultEditor)ed).getTextField();tf.setBackground(new Color(22,14,6));tf.setForeground(CREAM);tf.setBorder(BorderFactory.createLineBorder(DIVIDER,1));}
            JButton add=addBtn(); add.addActionListener(e->{ addToOrder(name,price,(int)sp.getValue()); sp.setValue(1); });
            row.add(nl); row.add(pl); row.add(sp); row.add(add);
            grid.add(row);
        }
        JScrollPane sc=new JScrollPane(grid); sc.setBorder(null); sc.getViewport().setBackground(BG); sc.getVerticalScrollBar().setUnitIncrement(18);
        return sc;
    }

    private JPanel buildOrderPanel() {
        JPanel panel=new JPanel(new BorderLayout()); panel.setBackground(SIDE_BG);
        JPanel titleBar=new JPanel(new FlowLayout(FlowLayout.LEFT,12,10)); titleBar.setBackground(NAV_BG); titleBar.setBorder(BorderFactory.createMatteBorder(0,0,1,0,DIVIDER));
        JLabel oi=new JLabel("\uD83E\uDDFE"); oi.setFont(new Font("Segoe UI Emoji",Font.PLAIN,16)); oi.setForeground(GOLD);
        JLabel ot=new JLabel("YOUR ORDER"); ot.setFont(new Font("Georgia",Font.BOLD,15)); ot.setForeground(GOLD);
        titleBar.add(oi); titleBar.add(ot);
        panel.add(titleBar, BorderLayout.NORTH);

        orderJList=new JList<>(orderListModel);
        orderJList.setFont(new Font("Monospaced",Font.PLAIN,12)); orderJList.setBackground(new Color(20,13,5)); orderJList.setForeground(CREAM);
        orderJList.setSelectionBackground(new Color(80,58,25)); orderJList.setSelectionForeground(GOLD); orderJList.setBorder(BorderFactory.createEmptyBorder(8,10,8,10));
        JScrollPane ls=new JScrollPane(orderJList); ls.setBorder(BorderFactory.createLineBorder(DIVIDER,1)); ls.getViewport().setBackground(new Color(20,13,5));
        panel.add(ls, BorderLayout.CENTER);

        JPanel bottom=new JPanel(new BorderLayout()); bottom.setBackground(SIDE_BG);
        JPanel summary=new JPanel(new GridLayout(6,1,3,3)); summary.setBackground(new Color(16,10,4));
        summary.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(1,0,0,0,DIVIDER),BorderFactory.createEmptyBorder(12,16,10,16)));

        itemCountLabel=new JLabel("Items: 0"); itemCountLabel.setFont(new Font("Georgia",Font.PLAIN,13)); itemCountLabel.setForeground(MUTED);
        totalLabel=new JLabel("Total:  Rs. 0.00"); totalLabel.setFont(new Font("Georgia",Font.BOLD,17)); totalLabel.setForeground(GOLD);

        JButton removeBtn=actionBtn("Remove Selected",RED);  removeBtn.addActionListener(e->removeSelected());
        JButton clearBtn =actionBtn("Clear All",ORANGE);     clearBtn.addActionListener(e->clearOrder());
        JButton printBtn =actionBtn("\uD83D\uDDA8 Print Receipt",GOLD_D); printBtn.addActionListener(e->printCurrentReceipt());

        summary.add(itemCountLabel); summary.add(totalLabel); summary.add(new JSeparator());
        summary.add(removeBtn); summary.add(clearBtn); summary.add(printBtn);

        JButton payBtn=new JButton("PROCEED TO PAYMENT  \u2192");
        payBtn.setFont(new Font("Georgia",Font.BOLD,14)); payBtn.setBackground(GOLD); payBtn.setForeground(new Color(12,7,3));
        payBtn.setOpaque(true); payBtn.setBorderPainted(false); payBtn.setFocusPainted(false); payBtn.setCursor(new Cursor(Cursor.HAND_CURSOR)); payBtn.setPreferredSize(new Dimension(0,52));
        payBtn.addMouseListener(new MouseAdapter(){public void mouseEntered(MouseEvent e){payBtn.setBackground(GOLD_L);}public void mouseExited(MouseEvent e){payBtn.setBackground(GOLD);}});
        payBtn.addActionListener(e->proceedToPayment());

        bottom.add(summary,BorderLayout.CENTER); bottom.add(payBtn,BorderLayout.SOUTH);
        panel.add(bottom,BorderLayout.SOUTH); panel.setMinimumSize(new Dimension(270,400));
        return panel;
    }

    private void addToOrder(String name,double price,int qty){
        for(int i=0;i<orderList.size();i++){
            if(orderList.get(i).getName().equals(name)){
                int nq=orderList.get(i).getQuantity()+qty;
                orderList.set(i,new OrderItem(name,price,nq));
                refreshOrder();
                JOptionPane.showMessageDialog(this,qty+"x "+name+" updated (qty: "+nq+")","Updated \u2714",JOptionPane.INFORMATION_MESSAGE);
                return;
            }
        }
        orderList.add(new OrderItem(name,price,qty)); refreshOrder();
        JOptionPane.showMessageDialog(this,qty+"x "+name+" added!","Added \u2714",JOptionPane.INFORMATION_MESSAGE);
    }

    private void removeSelected(){
        int idx=orderJList.getSelectedIndex();
        if(idx<0){JOptionPane.showMessageDialog(this,"Select an item first.","No Selection",JOptionPane.WARNING_MESSAGE);return;}
        if(idx<orderList.size()){orderList.remove(idx);refreshOrder();}
    }

    private void clearOrder(){
        if(orderList.isEmpty()) return;
        if(JOptionPane.showConfirmDialog(this,"Clear all items?","Clear Order",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION){ orderList.clear(); refreshOrder(); }
    }

    private void refreshOrder(){
        orderListModel.clear(); double total=0;
        for(OrderItem item:orderList){
            orderListModel.addElement(String.format("%-20s x%-3d  Rs.%.0f",item.getName(),item.getQuantity(),item.getSubtotal()));
            total+=item.getSubtotal();
        }
        totalLabel.setText(String.format("Total:  Rs. %.2f",total));
        itemCountLabel.setText("Items: "+orderList.size());
    }

    private void proceedToPayment(){
        if(orderList.isEmpty()){JOptionPane.showMessageDialog(this,"Please add items first.","Empty Order",JOptionPane.WARNING_MESSAGE);return;}
        new PaymentFrame(loggedInUser,new ArrayList<>(orderList)).setVisible(true); dispose();
    }

    private void printCurrentReceipt(){
        if(orderList.isEmpty()){JOptionPane.showMessageDialog(this,"No items to print.","Empty Order",JOptionPane.WARNING_MESSAGE);return;}
        PrinterJob job=PrinterJob.getPrinterJob();
        job.setPrintable((graphics,pageFormat,pageIndex)->{
            if(pageIndex>0) return Printable.NO_SUCH_PAGE;
            Graphics2D g=(Graphics2D)graphics; g.translate(pageFormat.getImageableX(),pageFormat.getImageableY());
            g.setFont(new Font("Monospaced",Font.PLAIN,10));
            int y=20; double sub=0;
            g.drawString("===== GOLDEN BREW CAFE =====",10,y); y+=16;
            g.drawString("----------------------------",10,y); y+=16;
            for(OrderItem item:orderList){ g.drawString(String.format("%-16s x%d Rs.%.0f",item.getName(),item.getQuantity(),item.getSubtotal()),10,y); y+=14; sub+=item.getSubtotal(); }
            g.drawString("----------------------------",10,y); y+=16;
            g.drawString(String.format("TOTAL: Rs. %.2f",sub+sub*0.05),10,y);
            return Printable.PAGE_EXISTS;
        });
        if(job.printDialog()) try{job.print();}catch(Exception ex){JOptionPane.showMessageDialog(this,"Print error: "+ex.getMessage(),"Error",JOptionPane.ERROR_MESSAGE);}
    }

    private JButton addBtn(){
        JButton b=new JButton("\u2795 Add"); b.setFont(new Font("Georgia",Font.BOLD,12)); b.setBackground(GREEN); b.setForeground(new Color(14,9,4));
        b.setOpaque(true); b.setBorderPainted(false); b.setFocusPainted(false); b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.addMouseListener(new MouseAdapter(){public void mouseEntered(MouseEvent e){b.setBackground(GREEN_L);}public void mouseExited(MouseEvent e){b.setBackground(GREEN);}});
        return b;
    }
    private JButton actionBtn(String t,Color c){
        JButton b=new JButton(t); b.setFont(new Font("Georgia",Font.PLAIN,12)); b.setBackground(new Color(28,18,7)); b.setForeground(MUTED);
        b.setOpaque(true); b.setBorder(BorderFactory.createLineBorder(c,1)); b.setFocusPainted(false); b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.addMouseListener(new MouseAdapter(){public void mouseEntered(MouseEvent e){b.setForeground(CREAM);b.setBackground(c);}public void mouseExited(MouseEvent e){b.setForeground(MUTED);b.setBackground(new Color(28,18,7));}});
        return b;
    }
    private JButton navBtn(String t,Color c){
        JButton b=new JButton(t); b.setFont(new Font("Georgia",Font.BOLD,12)); b.setBackground(new Color(28,18,8)); b.setForeground(MUTED);
        b.setOpaque(true); b.setBorder(BorderFactory.createLineBorder(c,1)); b.setFocusPainted(false); b.setCursor(new Cursor(Cursor.HAND_CURSOR)); b.setPreferredSize(new Dimension(88,30));
        b.addMouseListener(new MouseAdapter(){public void mouseEntered(MouseEvent e){b.setBackground(c);b.setForeground(CREAM);}public void mouseExited(MouseEvent e){b.setBackground(new Color(28,18,8));b.setForeground(MUTED);}});
        return b;
    }
    private JLabel hdrLabel(String t){JLabel l=new JLabel(t);l.setFont(new Font("Georgia",Font.BOLD,11));l.setForeground(GOLD_D);return l;}
}

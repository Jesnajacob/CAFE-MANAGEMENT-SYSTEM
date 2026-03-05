package cafemanagement;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.awt.print.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

public class PaymentFrame extends JFrame {
    private String staffName;
    private List<OrderItem> orderList;
    private double subtotal, taxAmount, grandTotal;
    private static final double TAX_RATE = 0.05;
    private JTextArea receiptArea;
    private JLabel grandTotalLabel, changeLabel;
    private JTextField cashGivenField;
    private JComboBox<String> paymentMethodCombo;
    private JPanel cashPanel;
    private int savedOrderId = -1;

    private static final Color BG         = new Color(14,9,4);
    private static final Color NAV_BG     = new Color(20,12,4);
    private static final Color GOLD       = new Color(212,175,95);
    private static final Color GOLD_L     = new Color(240,210,140);
    private static final Color GOLD_D     = new Color(130,100,45);
    private static final Color CREAM      = new Color(255,248,225);
    private static final Color MUTED      = new Color(150,125,80);
    private static final Color FIELD_BG   = new Color(18,11,4);
    private static final Color FIELD_BDR  = new Color(60,42,18);
    private static final Color DIVIDER    = new Color(50,34,14);
    private static final Color SUCCESS    = new Color(80,170,100);
    private static final Color ORANGE     = new Color(190,110,35);
    private static final Color RED        = new Color(170,50,40);
    private static final Color RECEIPT_BG = new Color(16,10,3);
    private static final Color SUM_BG     = new Color(24,15,6);

    public PaymentFrame(String staffName, List<OrderItem> orderList) {
        this.staffName=staffName; this.orderList=orderList;
        calcTotals(); setupWindow(); buildUI(); generateReceipt();
    }

    private void setupWindow() {
        setTitle("Golden Brew — Payment");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setExtendedState(MAXIMIZED_BOTH);
        setMinimumSize(new Dimension(850,600));
    }

    private void calcTotals() {
        subtotal=0; for(OrderItem i:orderList) subtotal+=i.getSubtotal();
        taxAmount=subtotal*TAX_RATE; grandTotal=subtotal+taxAmount;
    }

    private void buildUI() {
        BufferedImage bg=CafeResources.getBackground();
        JPanel root=new JPanel(new BorderLayout(0,0)); root.setBackground(BG);
        root.add(buildHeader(bg),BorderLayout.NORTH);
        root.add(buildCenter(),BorderLayout.CENTER);
        root.add(buildFooter(),BorderLayout.SOUTH);
        setContentPane(root);
    }

    private JPanel buildHeader(BufferedImage bg) {
        JPanel header=new JPanel(new BorderLayout()) {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if(bg!=null){ Graphics2D g2=(Graphics2D)g.create(); g2.drawImage(bg,0,-(bg.getHeight()/3),getWidth(),bg.getHeight(),this); g2.setColor(new Color(0,0,0,190)); g2.fillRect(0,0,getWidth(),getHeight()); g2.dispose(); }
            }
        };
        header.setBackground(NAV_BG);
        header.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0,0,1,0,DIVIDER),BorderFactory.createEmptyBorder(14,24,14,24)));
        JPanel left=new JPanel(new FlowLayout(FlowLayout.LEFT,12,0)); left.setOpaque(false);
        JLabel icon=new JLabel("\uD83D\uDCB3"); icon.setFont(new Font("Segoe UI Emoji",Font.PLAIN,24)); icon.setForeground(GOLD);
        JLabel title=new JLabel("PAYMENT  &  BILLING"); title.setFont(new Font("Georgia",Font.BOLD,19)); title.setForeground(GOLD);
        left.add(icon); left.add(title);
        JLabel date=new JLabel(new SimpleDateFormat("dd  MMM  yyyy   HH:mm").format(new Date()));
        date.setFont(new Font("Georgia",Font.PLAIN,13)); date.setForeground(GOLD_D);
        header.add(left,BorderLayout.WEST); header.add(date,BorderLayout.EAST);
        return header;
    }

    private JPanel buildCenter() {
        JPanel c=new JPanel(new GridLayout(1,2,16,0)); c.setBackground(BG); c.setBorder(BorderFactory.createEmptyBorder(16,20,10,20));
        c.add(buildReceiptPanel()); c.add(buildPaymentPanel());
        return c;
    }

    private JPanel buildReceiptPanel() {
        JPanel p=new JPanel(new BorderLayout()); p.setBackground(RECEIPT_BG); p.setBorder(BorderFactory.createLineBorder(DIVIDER,1));
        JPanel bar=new JPanel(new FlowLayout(FlowLayout.LEFT,12,8)); bar.setBackground(NAV_BG); bar.setBorder(BorderFactory.createMatteBorder(0,0,1,0,DIVIDER));
        JLabel ri=new JLabel("\uD83D\uDCCB"); ri.setFont(new Font("Segoe UI Emoji",Font.PLAIN,15)); ri.setForeground(GOLD);
        JLabel rt=new JLabel("ORDER RECEIPT"); rt.setFont(new Font("Georgia",Font.BOLD,13)); rt.setForeground(GOLD);

        JButton printBtn=new JButton("\uD83D\uDDA8 Print"); printBtn.setFont(new Font("Georgia",Font.BOLD,11));
        printBtn.setBackground(GOLD_D); printBtn.setForeground(BG); printBtn.setOpaque(true); printBtn.setBorderPainted(false); printBtn.setFocusPainted(false);
        printBtn.setCursor(new Cursor(Cursor.HAND_CURSOR)); printBtn.setPreferredSize(new Dimension(80,26));
        printBtn.addActionListener(e->printReceipt());
        bar.add(ri); bar.add(rt); bar.add(Box.createHorizontalGlue()); bar.add(printBtn);
        p.add(bar,BorderLayout.NORTH);

        receiptArea=new JTextArea(); receiptArea.setFont(new Font("Monospaced",Font.PLAIN,12));
        receiptArea.setBackground(RECEIPT_BG); receiptArea.setForeground(CREAM); receiptArea.setEditable(false);
        receiptArea.setMargin(new Insets(14,16,14,16));
        JScrollPane sc=new JScrollPane(receiptArea); sc.setBorder(null); sc.getViewport().setBackground(RECEIPT_BG);
        p.add(sc,BorderLayout.CENTER);
        return p;
    }

    private JPanel buildPaymentPanel() {
        JPanel panel=new JPanel(new BorderLayout()); panel.setBackground(new Color(20,12,4)); panel.setBorder(BorderFactory.createLineBorder(DIVIDER,1));
        JPanel bar=new JPanel(new FlowLayout(FlowLayout.LEFT,12,8)); bar.setBackground(NAV_BG); bar.setBorder(BorderFactory.createMatteBorder(0,0,1,0,DIVIDER));
        JLabel pi=new JLabel("\uD83D\uDCB0"); pi.setFont(new Font("Segoe UI Emoji",Font.PLAIN,15)); pi.setForeground(GOLD);
        JLabel pt=new JLabel("PAYMENT DETAILS"); pt.setFont(new Font("Georgia",Font.BOLD,13)); pt.setForeground(GOLD);
        bar.add(pi); bar.add(pt); panel.add(bar,BorderLayout.NORTH);

        JPanel form=new JPanel(); form.setLayout(new BoxLayout(form,BoxLayout.Y_AXIS));
        form.setBackground(new Color(20,12,4)); form.setBorder(BorderFactory.createEmptyBorder(18,22,18,22));

        // Summary box
        JPanel sum=new JPanel(new GridLayout(4,2,6,6)); sum.setBackground(SUM_BG);
        sum.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(DIVIDER,1),BorderFactory.createEmptyBorder(14,16,14,16)));
        sum.add(il("Subtotal:")); sum.add(vl(String.format("Rs. %.2f",subtotal)));
        sum.add(il("Tax (5%):")); sum.add(vl(String.format("Rs. %.2f",taxAmount)));
        JPanel hr1=new JPanel(); hr1.setBackground(DIVIDER); JPanel hr2=new JPanel(); hr2.setBackground(DIVIDER);
        sum.add(hr1); sum.add(hr2);
        JLabel gtk=il("GRAND TOTAL:"); gtk.setFont(new Font("Georgia",Font.BOLD,15)); gtk.setForeground(GOLD);
        grandTotalLabel=new JLabel(String.format("Rs. %.2f",grandTotal)); grandTotalLabel.setFont(new Font("Georgia",Font.BOLD,22)); grandTotalLabel.setForeground(SUCCESS);
        sum.add(gtk); sum.add(grandTotalLabel);
        sum.setMaximumSize(new Dimension(Integer.MAX_VALUE,sum.getPreferredSize().height));
        form.add(sum); form.add(Box.createVerticalStrut(18));

        JLabel ml=new JLabel("Payment Method"); ml.setFont(new Font("Georgia",Font.BOLD,12)); ml.setForeground(GOLD_D); ml.setAlignmentX(LEFT_ALIGNMENT);
        form.add(ml); form.add(Box.createVerticalStrut(6));

        paymentMethodCombo=new JComboBox<>(new String[]{"\uD83D\uDCB5  Cash","\uD83D\uDCB3  Card / Tap","\uD83D\uDCF1  UPI / QR Code"});
        paymentMethodCombo.setFont(new Font("Georgia",Font.PLAIN,14)); paymentMethodCombo.setBackground(FIELD_BG); paymentMethodCombo.setForeground(CREAM);
        paymentMethodCombo.setMaximumSize(new Dimension(Integer.MAX_VALUE,40));
        form.add(paymentMethodCombo); form.add(Box.createVerticalStrut(14));

        cashPanel=new JPanel(new GridLayout(2,2,8,8)); cashPanel.setBackground(new Color(20,12,4)); cashPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE,90));
        cashPanel.add(il("Amount Given (Rs.):"));
        cashGivenField=new JTextField("0"); cashGivenField.setFont(new Font("Georgia",Font.PLAIN,15));
        cashGivenField.setBackground(FIELD_BG); cashGivenField.setForeground(CREAM); cashGivenField.setCaretColor(GOLD); cashGivenField.setHorizontalAlignment(JTextField.RIGHT);
        cashGivenField.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(FIELD_BDR,1),BorderFactory.createEmptyBorder(6,10,6,10)));
        cashGivenField.addFocusListener(new FocusAdapter(){public void focusGained(FocusEvent e){cashGivenField.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(GOLD,1),BorderFactory.createEmptyBorder(6,10,6,10)));}public void focusLost(FocusEvent e){cashGivenField.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(FIELD_BDR,1),BorderFactory.createEmptyBorder(6,10,6,10)));}});
        cashGivenField.addKeyListener(new KeyAdapter(){ public void keyReleased(KeyEvent e){calcChange();}});
        cashPanel.add(cashGivenField);
        cashPanel.add(il("Change:"));
        changeLabel=new JLabel("Rs. 0.00"); changeLabel.setFont(new Font("Georgia",Font.BOLD,15)); changeLabel.setForeground(SUCCESS);
        cashPanel.add(changeLabel);
        form.add(cashPanel); form.add(Box.createVerticalStrut(18));

        JButton confirmBtn=new JButton("CONFIRM PAYMENT  \u2714");
        confirmBtn.setFont(new Font("Georgia",Font.BOLD,14)); confirmBtn.setBackground(SUCCESS); confirmBtn.setForeground(BG);
        confirmBtn.setOpaque(true); confirmBtn.setBorderPainted(false); confirmBtn.setFocusPainted(false); confirmBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        confirmBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE,50)); confirmBtn.setAlignmentX(LEFT_ALIGNMENT);
        confirmBtn.addMouseListener(new MouseAdapter(){public void mouseEntered(MouseEvent e){confirmBtn.setBackground(new Color(100,195,120));}public void mouseExited(MouseEvent e){confirmBtn.setBackground(SUCCESS);}});
        confirmBtn.addActionListener(e->confirmPayment());
        form.add(confirmBtn);
        panel.add(form,BorderLayout.CENTER);

        paymentMethodCombo.addActionListener(e->{
            boolean isCash=paymentMethodCombo.getSelectedIndex()==0;
            cashPanel.setVisible(isCash);
            if(isCash){cashGivenField.setText("0");changeLabel.setText("Rs. 0.00");changeLabel.setForeground(SUCCESS);}
        });
        return panel;
    }

    private JPanel buildFooter() {
        JPanel f=new JPanel(new FlowLayout(FlowLayout.CENTER,20,10)); f.setBackground(NAV_BG); f.setBorder(BorderFactory.createMatteBorder(1,0,0,0,DIVIDER));
        JButton back=fBtn("Back to Menu",ORANGE); back.addActionListener(e->{ if(JOptionPane.showConfirmDialog(this,"Go back? Order will be lost.","Back",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION){dispose();new MenuFrame(staffName).setVisible(true);}});
        JButton exit=fBtn("Exit System",RED); exit.addActionListener(e->{ if(JOptionPane.showConfirmDialog(this,"Exit?","Exit",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION) System.exit(0);});
        f.add(back); f.add(exit); return f;
    }

    private void generateReceipt() {
        StringBuilder sb=new StringBuilder();
        String line="================================================";
        String dash="------------------------------------------------";
        sb.append(line).append("\n");
        sb.append("          \u2615  THE GOLDEN BREW CAFÉ  \u2615\n");
        sb.append("          123 Coffee Lane, Bean Street\n");
        sb.append("          Phone: +91-9876543210\n");
        sb.append(dash).append("\n");
        sb.append(String.format("  Date  : %s\n",new SimpleDateFormat("dd/MM/yyyy  HH:mm:ss").format(new Date())));
        sb.append(String.format("  Staff : %s\n",staffName.toUpperCase()));
        sb.append(String.format("  Bill# : CAFE%04d\n",(int)(Math.random()*9000)+1000));
        sb.append(line).append("\n");
        sb.append(String.format("  %-22s %6s %10s\n","ITEM","QTY","AMOUNT"));
        sb.append(dash).append("\n");
        for(OrderItem item:orderList) sb.append(String.format("  %-22s x%-4d Rs.%7.2f\n",item.getName(),item.getQuantity(),item.getSubtotal()));
        sb.append(dash).append("\n");
        sb.append(String.format("  %-28s Rs.%7.2f\n","SUBTOTAL:",subtotal));
        sb.append(String.format("  %-28s Rs.%7.2f\n","TAX (5%):",taxAmount));
        sb.append(line).append("\n");
        sb.append(String.format("  %-28s Rs.%7.2f\n","GRAND TOTAL:",grandTotal));
        sb.append(line).append("\n");
        sb.append("     Thank you for visiting Golden Brew!\n");
        sb.append("            Please come again! \uD83D\uDE0A\n");
        sb.append(line).append("\n");
        receiptArea.setText(sb.toString()); receiptArea.setCaretPosition(0);
    }

    private void calcChange() {
        try {
            String t=cashGivenField.getText().trim(); if(t.isEmpty()){changeLabel.setText("Rs. 0.00");changeLabel.setForeground(SUCCESS);return;}
            double given=Double.parseDouble(t), change=given-grandTotal;
            if(change>=0){changeLabel.setText(String.format("Rs. %.2f",change));changeLabel.setForeground(SUCCESS);}
            else{changeLabel.setText(String.format("Short Rs. %.2f",Math.abs(change)));changeLabel.setForeground(new Color(220,80,70));}
        }catch(NumberFormatException ex){changeLabel.setText("Invalid amount");changeLabel.setForeground(new Color(220,80,70));}
    }

    private void confirmPayment() {
        String method=(String)paymentMethodCombo.getSelectedItem();
        if(paymentMethodCombo.getSelectedIndex()==0){
            try{
                String t=cashGivenField.getText().trim();
                if(t.isEmpty()||t.equals("0")){JOptionPane.showMessageDialog(this,"Enter cash amount given.","Missing Amount",JOptionPane.WARNING_MESSAGE);return;}
                double given=Double.parseDouble(t);
                if(given<grandTotal){JOptionPane.showMessageDialog(this,String.format("Cash (Rs. %.2f) < Total (Rs. %.2f)!",given,grandTotal),"Insufficient",JOptionPane.ERROR_MESSAGE);return;}
                doSaveAndShow(method,given,given-grandTotal);
            }catch(NumberFormatException e){JOptionPane.showMessageDialog(this,"Enter a valid cash amount.","Invalid",JOptionPane.ERROR_MESSAGE);}
        }else{
            doSaveAndShow(method,grandTotal,0);
        }
    }

    private void doSaveAndShow(String method,double cashGiven,double change){
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        savedOrderId=DatabaseHelper.saveOrder(staffName,orderList,subtotal,taxAmount,grandTotal,method,cashGiven,change);
        // Update receipt with real order ID
        if(savedOrderId>0) receiptArea.setText(receiptArea.getText().replaceFirst("CAFE\\d{4}",String.format("CAFE%04d",savedOrderId)));
        setCursor(Cursor.getDefaultCursor());
        showSuccess(method,change);
    }

    private void showSuccess(String method,double change){
        StringBuilder msg=new StringBuilder();
        msg.append("\u2714  PAYMENT SUCCESSFUL!\n\n");
        if(savedOrderId>0) msg.append(String.format("   Order # : CAFE%04d\n",savedOrderId));
        msg.append(String.format("   Method  : %s\n",method.replaceAll("[^\\x00-\\x7F]","").trim()));
        msg.append(String.format("   Total   : Rs. %.2f\n",grandTotal));
        if(paymentMethodCombo.getSelectedIndex()==0&&change>0) msg.append(String.format("   Change  : Rs. %.2f\n",change));
        if(savedOrderId<0) msg.append("\n   \u26A0 Could not save to DB (offline mode)");
        msg.append("\n\n   Thank you for visiting Golden Brew!  \u2615");
        String[] opts={"\uD83D\uDDA8 Print & New Order","\uD83C\uDF7D  New Order","\uD83D\uDEAA  Exit"};
        int c=JOptionPane.showOptionDialog(this,msg.toString(),"Payment Confirmed",JOptionPane.DEFAULT_OPTION,JOptionPane.INFORMATION_MESSAGE,null,opts,opts[1]);
        if(c==0){printReceipt();dispose();new MenuFrame(staffName).setVisible(true);}
        else if(c==1){dispose();new MenuFrame(staffName).setVisible(true);}
        else System.exit(0);
    }

    private void printReceipt(){
        PrinterJob job=PrinterJob.getPrinterJob();
        final String text=receiptArea.getText();
        job.setPrintable((g,pf,pi)->{
            if(pi>0) return Printable.NO_SUCH_PAGE;
            Graphics2D g2=(Graphics2D)g; g2.translate(pf.getImageableX(),pf.getImageableY());
            g2.setFont(new Font("Monospaced",Font.PLAIN,9));
            int y=15, lineH=12;
            for(String line:text.split("\n")){ g2.drawString(line,5,y); y+=lineH; }
            return Printable.PAGE_EXISTS;
        });
        if(job.printDialog()) try{job.print();}catch(Exception ex){JOptionPane.showMessageDialog(this,"Print error: "+ex.getMessage(),"Error",JOptionPane.ERROR_MESSAGE);}
    }

    private JButton fBtn(String t,Color c){
        JButton b=new JButton(t); b.setFont(new Font("Georgia",Font.PLAIN,13)); b.setBackground(new Color(28,18,7)); b.setForeground(MUTED);
        b.setOpaque(true); b.setBorder(BorderFactory.createLineBorder(c,1)); b.setFocusPainted(false); b.setCursor(new Cursor(Cursor.HAND_CURSOR)); b.setPreferredSize(new Dimension(160,38));
        b.addMouseListener(new MouseAdapter(){public void mouseEntered(MouseEvent e){b.setBackground(c);b.setForeground(CREAM);}public void mouseExited(MouseEvent e){b.setBackground(new Color(28,18,7));b.setForeground(MUTED);}});
        return b;
    }
    private JLabel il(String t){JLabel l=new JLabel(t);l.setFont(new Font("Georgia",Font.BOLD,13));l.setForeground(MUTED);return l;}
    private JLabel vl(String t){JLabel l=new JLabel(t);l.setFont(new Font("Georgia",Font.BOLD,14));l.setForeground(GOLD);return l;}
}

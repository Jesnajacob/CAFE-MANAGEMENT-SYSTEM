package cafemanagement;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;

public class LoginFrame extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JLabel statusLabel;

    private static final Color GOLD       = new Color(212,175,95);
    private static final Color GOLD_LIGHT = new Color(240,210,140);
    private static final Color GOLD_DIM   = new Color(130,100,45);
    private static final Color CREAM      = new Color(255,248,225);
    private static final Color TEXT_MUTED = new Color(150,125,80);
    private static final Color DIVIDER    = new Color(80,58,25);
    private static final Color SUCCESS    = new Color(100,200,120);
    private static final Color ERROR_C    = new Color(220,85,75);

    public LoginFrame() {
        setupWindow();
        buildUI();
    }

    private void setupWindow() {
        setTitle("Golden Brew — Café Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setMinimumSize(new Dimension(800,600));
    }

    private void buildUI() {
        BufferedImage bg = CafeResources.getBackground();

        JPanel outerBg = new JPanel(new GridBagLayout()) {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D)g.create();
                if (bg != null) g2.drawImage(bg,0,0,getWidth(),getHeight(),this);
                else { g2.setColor(new Color(14,9,4)); g2.fillRect(0,0,getWidth(),getHeight()); }
                g2.setColor(new Color(0,0,0,155));
                g2.fillRect(0,0,getWidth(),getHeight());
                g2.dispose();
            }
        };
        outerBg.setOpaque(true);

        // Frosted card
        JPanel card = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(10,6,2,225));
                g2.fillRoundRect(0,0,getWidth()-1,getHeight()-1,18,18);
                g2.setColor(new Color(212,175,95,80));
                g2.setStroke(new BasicStroke(1.2f));
                g2.drawRoundRect(0,0,getWidth()-1,getHeight()-1,18,18);
                g2.dispose();
            }
        };
        card.setLayout(new BoxLayout(card,BoxLayout.Y_AXIS));
        card.setOpaque(false);
        card.setPreferredSize(new Dimension(430,600));
        card.setMaximumSize(new Dimension(430,600));
        card.setBorder(BorderFactory.createEmptyBorder(44,54,42,54));

        JLabel coffeeIcon = cx("\u2615");
        coffeeIcon.setFont(new Font("Segoe UI Emoji",Font.PLAIN,52)); coffeeIcon.setForeground(GOLD);
        card.add(coffeeIcon); card.add(Box.createVerticalStrut(8));

        JLabel title = cx("GOLDEN BREW");
        title.setFont(new Font("Georgia",Font.BOLD,30)); title.setForeground(GOLD);
        card.add(title); card.add(Box.createVerticalStrut(4));

        JLabel sub = cx("CAFÉ MANAGEMENT SYSTEM");
        sub.setFont(new Font("Georgia",Font.PLAIN,10)); sub.setForeground(GOLD_DIM);
        card.add(sub); card.add(Box.createVerticalStrut(6));

        JPanel line = new JPanel(); line.setOpaque(false);
        line.setBorder(BorderFactory.createMatteBorder(1,0,0,0,DIVIDER));
        line.setMaximumSize(new Dimension(Integer.MAX_VALUE,1));
        card.add(line); card.add(Box.createVerticalStrut(26));

        card.add(fl("USERNAME")); card.add(Box.createVerticalStrut(5));
        usernameField = tf(false); card.add(usernameField); card.add(Box.createVerticalStrut(16));

        card.add(fl("PASSWORD")); card.add(Box.createVerticalStrut(5));
        passwordField = (JPasswordField)tf(true); card.add(passwordField); card.add(Box.createVerticalStrut(8));

        JLabel hint = cx("admin / admin123   ·   staff / staff123");
        hint.setFont(new Font("Georgia",Font.ITALIC,11)); hint.setForeground(new Color(100,78,35));
        card.add(hint); card.add(Box.createVerticalStrut(22));

        JButton loginBtn = goldBtn("SIGN  IN");
        loginBtn.addActionListener(e -> performLogin());
        card.add(loginBtn); card.add(Box.createVerticalStrut(10));

        JButton clearBtn = outlineBtn("CLEAR");
        clearBtn.addActionListener(e -> { usernameField.setText(""); passwordField.setText(""); statusLabel.setText(" "); usernameField.requestFocus(); });
        card.add(clearBtn); card.add(Box.createVerticalStrut(14));

        statusLabel = new JLabel(" ",SwingConstants.CENTER);
        statusLabel.setFont(new Font("Georgia",Font.ITALIC,13));
        statusLabel.setForeground(TEXT_MUTED); statusLabel.setAlignmentX(CENTER_ALIGNMENT);
        card.add(statusLabel);

        outerBg.add(card);

        JLabel footer = new JLabel("\u00A9 2024 Golden Brew Café  ·  All Rights Reserved",SwingConstants.CENTER);
        footer.setFont(new Font("Georgia",Font.PLAIN,11)); footer.setForeground(new Color(90,70,30));
        footer.setBackground(new Color(0,0,0,180)); footer.setOpaque(true);
        footer.setBorder(BorderFactory.createEmptyBorder(8,0,8,0));

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(new Color(14,9,4));
        root.add(outerBg,BorderLayout.CENTER); root.add(footer,BorderLayout.SOUTH);
        setContentPane(root);

        usernameField.addKeyListener(new KeyAdapter() { public void keyPressed(KeyEvent e) { if(e.getKeyCode()==KeyEvent.VK_ENTER) passwordField.requestFocus(); } });
        passwordField.addKeyListener(new KeyAdapter() { public void keyPressed(KeyEvent e) { if(e.getKeyCode()==KeyEvent.VK_ENTER) performLogin(); } });
    }

    private void performLogin() {
        String user = usernameField.getText().trim();
        String pass = new String(passwordField.getPassword()).trim();
        if (user.isEmpty()||pass.isEmpty()) { statusLabel.setText("Please enter both fields"); statusLabel.setForeground(ERROR_C); return; }
        statusLabel.setText("Verifying..."); statusLabel.setForeground(TEXT_MUTED);
        new Thread(() -> {
            String role = DatabaseHelper.validateLogin(user,pass);
            SwingUtilities.invokeLater(() -> {
                if (role!=null) {
                    statusLabel.setText("Welcome, "+user.toUpperCase()+"!"); statusLabel.setForeground(SUCCESS);
                    passwordField.setText("");
                    Timer t = new Timer(800, ev -> { dispose(); if("admin".equalsIgnoreCase(role)) new AdminDashboard(user).setVisible(true); else new MenuFrame(user).setVisible(true); });
                    t.setRepeats(false); t.start();
                } else {
                    statusLabel.setText("Invalid credentials"); statusLabel.setForeground(ERROR_C);
                    passwordField.setText(""); passwordField.requestFocus();
                }
            });
        }).start();
    }

    private JTextField tf(boolean pwd) {
        JTextField f = pwd ? new JPasswordField(22) : new JTextField(22);
        f.setFont(new Font("Georgia",Font.PLAIN,15));
        f.setBackground(new Color(16,10,4)); f.setForeground(CREAM); f.setCaretColor(GOLD);
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE,44));
        if(pwd) ((JPasswordField)f).setEchoChar('\u25CF');
        f.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(DIVIDER,1),BorderFactory.createEmptyBorder(8,12,8,12)));
        f.addFocusListener(new FocusAdapter(){
            public void focusGained(FocusEvent e){f.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(GOLD,1),BorderFactory.createEmptyBorder(8,12,8,12)));}
            public void focusLost(FocusEvent e){f.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(DIVIDER,1),BorderFactory.createEmptyBorder(8,12,8,12)));}
        });
        return f;
    }

    private JButton goldBtn(String t) {
        JButton b=new JButton(t); b.setFont(new Font("Georgia",Font.BOLD,14));
        b.setBackground(GOLD); b.setForeground(new Color(12,7,3)); b.setOpaque(true); b.setBorderPainted(false); b.setFocusPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR)); b.setMaximumSize(new Dimension(Integer.MAX_VALUE,46)); b.setAlignmentX(CENTER_ALIGNMENT);
        b.addMouseListener(new MouseAdapter(){public void mouseEntered(MouseEvent e){b.setBackground(GOLD_LIGHT);}public void mouseExited(MouseEvent e){b.setBackground(GOLD);}});
        return b;
    }
    private JButton outlineBtn(String t) {
        JButton b=new JButton(t); b.setFont(new Font("Georgia",Font.PLAIN,13));
        b.setBackground(new Color(18,11,4)); b.setForeground(TEXT_MUTED); b.setOpaque(true);
        b.setBorder(BorderFactory.createLineBorder(DIVIDER,1)); b.setFocusPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR)); b.setMaximumSize(new Dimension(Integer.MAX_VALUE,40)); b.setAlignmentX(CENTER_ALIGNMENT);
        b.addMouseListener(new MouseAdapter(){public void mouseEntered(MouseEvent e){b.setForeground(GOLD);b.setBorder(BorderFactory.createLineBorder(GOLD_DIM,1));}public void mouseExited(MouseEvent e){b.setForeground(TEXT_MUTED);b.setBorder(BorderFactory.createLineBorder(DIVIDER,1));}});
        return b;
    }
    private JLabel cx(String t){JLabel l=new JLabel(t,SwingConstants.CENTER);l.setAlignmentX(CENTER_ALIGNMENT);return l;}
    private JLabel fl(String t){JLabel l=new JLabel(t);l.setFont(new Font("Georgia",Font.BOLD,10));l.setForeground(GOLD_DIM);l.setAlignmentX(LEFT_ALIGNMENT);return l;}
}

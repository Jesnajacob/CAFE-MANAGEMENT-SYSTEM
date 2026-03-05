package cafemanagement;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper {

    // ── LOGIN ─────────────────────────────────────────────────────────────
    public static String validateLogin(String username, String password) {
        String sql="SELECT role FROM cafe_users WHERE LOWER(username)=LOWER(?) AND password=?";
        try(Connection c=DBConnection.getConnection(); PreparedStatement ps=c.prepareStatement(sql)){
            ps.setString(1,username.trim()); ps.setString(2,password.trim());
            try(ResultSet rs=ps.executeQuery()){ if(rs.next()) return rs.getString("role"); }
        }catch(SQLException e){ System.err.println("[DB] login: "+e.getMessage()); }
        return null;
    }

    // ── USERS / STAFF ─────────────────────────────────────────────────────
    public static boolean addUser(String username,String password,String role){
        String sql="INSERT INTO cafe_users(username,password,role) VALUES(?,?,?)";
        try(Connection c=DBConnection.getConnection(); PreparedStatement ps=c.prepareStatement(sql)){
            ps.setString(1,username); ps.setString(2,password); ps.setString(3,role);
            ps.executeUpdate(); return true;
        }catch(SQLException e){ System.err.println("[DB] addUser: "+e.getMessage()); return false; }
    }

    public static boolean deleteUser(int userId){
        String sql="DELETE FROM cafe_users WHERE user_id=?";
        try(Connection c=DBConnection.getConnection(); PreparedStatement ps=c.prepareStatement(sql)){
            ps.setInt(1,userId); ps.executeUpdate(); return true;
        }catch(SQLException e){ System.err.println("[DB] deleteUser: "+e.getMessage()); return false; }
    }

    public static boolean updatePassword(int userId,String newPassword){
        String sql="UPDATE cafe_users SET password=? WHERE user_id=?";
        try(Connection c=DBConnection.getConnection(); PreparedStatement ps=c.prepareStatement(sql)){
            ps.setString(1,newPassword); ps.setInt(2,userId); ps.executeUpdate(); return true;
        }catch(SQLException e){ System.err.println("[DB] updatePassword: "+e.getMessage()); return false; }
    }

    public static List<String[]> getAllStaff(){
        String sql="SELECT user_id,username,role,TO_CHAR(created_at,'DD/MM/YYYY') as created FROM cafe_users ORDER BY user_id";
        List<String[]> rows=new ArrayList<>();
        try(Connection c=DBConnection.getConnection(); PreparedStatement ps=c.prepareStatement(sql); ResultSet rs=ps.executeQuery()){
            while(rs.next()) rows.add(new String[]{rs.getString("user_id"),rs.getString("username"),rs.getString("role"),rs.getString("created")});
        }catch(SQLException e){ System.err.println("[DB] getAllStaff: "+e.getMessage()); }
        return rows;
    }

    // ── MENU ─────────────────────────────────────────────────────────────
    public static String[][] getMenuByCategory(String category){
        String sql="SELECT item_name,price FROM cafe_menu WHERE category=? AND is_active=1 ORDER BY item_name";
        List<String[]> rows=new ArrayList<>();
        try(Connection c=DBConnection.getConnection(); PreparedStatement ps=c.prepareStatement(sql)){
            ps.setString(1,category);
            try(ResultSet rs=ps.executeQuery()){ while(rs.next()) rows.add(new String[]{rs.getString("item_name"),String.valueOf((int)rs.getDouble("price"))}); }
        }catch(SQLException e){ System.err.println("[DB] getMenuByCategory: "+e.getMessage()); }
        return rows.toArray(new String[0][]);
    }

    public static List<String[]> getAllMenuItemsAdmin(){
        String sql="SELECT item_id,item_name,category,price,is_active FROM cafe_menu ORDER BY category,item_name";
        List<String[]> rows=new ArrayList<>();
        try(Connection c=DBConnection.getConnection(); PreparedStatement ps=c.prepareStatement(sql); ResultSet rs=ps.executeQuery()){
            while(rs.next()) rows.add(new String[]{rs.getString("item_id"),rs.getString("item_name"),rs.getString("category"),rs.getString("price"),rs.getInt("is_active")==1?"YES":"NO"});
        }catch(SQLException e){ System.err.println("[DB] getAllMenuItemsAdmin: "+e.getMessage()); }
        return rows;
    }

    public static boolean addMenuItem(String name,String category,double price){
        String sql="INSERT INTO cafe_menu(item_name,category,price,is_active) VALUES(?,?,?,1)";
        try(Connection c=DBConnection.getConnection(); PreparedStatement ps=c.prepareStatement(sql)){
            ps.setString(1,name); ps.setString(2,category); ps.setDouble(3,price);
            ps.executeUpdate(); return true;
        }catch(SQLException e){ System.err.println("[DB] addMenuItem: "+e.getMessage()); return false; }
    }

    public static boolean updateMenuItem(int id,String name,String category,double price){
        String sql="UPDATE cafe_menu SET item_name=?,category=?,price=? WHERE item_id=?";
        try(Connection c=DBConnection.getConnection(); PreparedStatement ps=c.prepareStatement(sql)){
            ps.setString(1,name); ps.setString(2,category); ps.setDouble(3,price); ps.setInt(4,id);
            ps.executeUpdate(); return true;
        }catch(SQLException e){ System.err.println("[DB] updateMenuItem: "+e.getMessage()); return false; }
    }

    public static boolean setMenuItemActive(int id,boolean active){
        String sql="UPDATE cafe_menu SET is_active=? WHERE item_id=?";
        try(Connection c=DBConnection.getConnection(); PreparedStatement ps=c.prepareStatement(sql)){
            ps.setInt(1,active?1:0); ps.setInt(2,id); ps.executeUpdate(); return true;
        }catch(SQLException e){ System.err.println("[DB] setMenuItemActive: "+e.getMessage()); return false; }
    }

    // ── ORDERS ────────────────────────────────────────────────────────────
    public static int saveOrder(String staff,List<OrderItem> items,double subtotal,double tax,double grand,String method,double cashGiven,double change){
        String cleanMethod=method.replaceAll("[^\\x00-\\x7F]","").trim();
        if(cleanMethod.isEmpty()) cleanMethod=method.trim();
        System.out.println("[DB] saveOrder: method='"+cleanMethod+"' total="+grand+" items="+items.size());
        try(Connection conn=DBConnection.getConnection()){
            conn.setAutoCommit(false);
            try{
                int orderId=nextVal(conn,"cafe_order_seq");
                System.out.println("[DB] orderId="+orderId);

                try(PreparedStatement ps=conn.prepareStatement(
                    "INSERT INTO cafe_orders(order_id,staff_username,order_date,subtotal,tax_amount,grand_total,status) VALUES(?,?,SYSDATE,?,?,?,'COMPLETED')")){
                    ps.setInt(1,orderId); ps.setString(2,staff); ps.setDouble(3,subtotal); ps.setDouble(4,tax); ps.setDouble(5,grand);
                    System.out.println("[DB] cafe_orders: "+ps.executeUpdate()+" row(s)");
                }

                try(PreparedStatement ps=conn.prepareStatement(
                    "INSERT INTO cafe_order_items(item_id,order_id,item_name,quantity,unit_price,subtotal) VALUES(cafe_item_seq.NEXTVAL,?,?,?,?,?)")){
                    for(OrderItem item:items){ ps.setInt(1,orderId); ps.setString(2,item.getName()); ps.setInt(3,item.getQuantity()); ps.setDouble(4,item.getPrice()); ps.setDouble(5,item.getSubtotal()); ps.addBatch(); }
                    System.out.println("[DB] cafe_order_items: "+ps.executeBatch().length+" row(s)");
                }

                try(PreparedStatement ps=conn.prepareStatement(
                    "INSERT INTO cafe_payments(payment_id,order_id,payment_method,amount_paid,change_given,payment_date) VALUES(cafe_pay_seq.NEXTVAL,?,?,?,?,SYSDATE)")){
                    ps.setInt(1,orderId); ps.setString(2,cleanMethod); ps.setDouble(3,cashGiven>0?cashGiven:grand); ps.setDouble(4,change);
                    System.out.println("[DB] cafe_payments: "+ps.executeUpdate()+" row(s)");
                }

                conn.commit();
                System.out.println("[DB] Order #"+orderId+" committed!");
                return orderId;
            }catch(SQLException e){
                System.err.println("[DB] saveOrder failed: "+e.getMessage()); e.printStackTrace();
                try{conn.rollback();}catch(SQLException ex){}
                return -1;
            }
        }catch(SQLException e){ System.err.println("[DB] connection error: "+e.getMessage()); return -1; }
    }

    private static int nextVal(Connection conn,String seq) throws SQLException {
        try(Statement st=conn.createStatement(); ResultSet rs=st.executeQuery("SELECT "+seq+".NEXTVAL FROM DUAL")){
            if(rs.next()) return rs.getInt(1);
        }
        throw new SQLException("Cannot get NEXTVAL from "+seq);
    }

    // ── REPORTING ─────────────────────────────────────────────────────────
    public static double getTodaysTotalSales(){
        String sql="SELECT NVL(SUM(grand_total),0) AS total FROM cafe_orders WHERE TRUNC(order_date)=TRUNC(SYSDATE) AND status='COMPLETED'";
        try(Connection c=DBConnection.getConnection(); Statement st=c.createStatement(); ResultSet rs=st.executeQuery(sql)){
            if(rs.next()) return rs.getDouble("total");
        }catch(SQLException e){ System.err.println("[DB] getTodaySales: "+e.getMessage()); }
        return 0;
    }

    public static int getTodaysOrderCount(){
        String sql="SELECT COUNT(*) AS cnt FROM cafe_orders WHERE TRUNC(order_date)=TRUNC(SYSDATE) AND status='COMPLETED'";
        try(Connection c=DBConnection.getConnection(); Statement st=c.createStatement(); ResultSet rs=st.executeQuery(sql)){
            if(rs.next()) return rs.getInt("cnt");
        }catch(SQLException e){ System.err.println("[DB] getTodayOrderCount: "+e.getMessage()); }
        return 0;
    }

    public static List<String[]> getRecentOrders(){
        String sql="SELECT o.order_id,o.staff_username,TO_CHAR(o.order_date,'DD/MM/YY HH24:MI') AS dt,o.grand_total,p.payment_method "+
                   "FROM cafe_orders o JOIN cafe_payments p ON o.order_id=p.order_id "+
                   "ORDER BY o.order_date DESC FETCH FIRST 50 ROWS ONLY";
        List<String[]> rows=new ArrayList<>();
        try(Connection c=DBConnection.getConnection(); PreparedStatement ps=c.prepareStatement(sql); ResultSet rs=ps.executeQuery()){
            while(rs.next()) rows.add(new String[]{"CAFE"+String.format("%04d",rs.getInt("order_id")),rs.getString("staff_username"),rs.getString("dt"),String.format("Rs. %.2f",rs.getDouble("grand_total")),rs.getString("payment_method")});
        }catch(SQLException e){ System.err.println("[DB] getRecentOrders: "+e.getMessage()); }
        return rows;
    }

    public static boolean testConnection(){
        try(Connection c=DBConnection.getConnection()){ System.out.println("[DB] Test OK"); return true; }
        catch(SQLException e){ System.err.println("[DB] Test FAILED: "+e.getMessage()); return false; }
    }
}

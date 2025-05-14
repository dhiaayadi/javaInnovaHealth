package services;

import entities.Categorie;
import entities.Notification;
import utils.MyDB;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class NotificationService {

    public Connection conx;
    public Statement stm;


    public NotificationService() {
        conx = MyDB.getInstance().getConx();
    }

    public void ajouter(Notification n) {
        String req =
                "INSERT INTO notification (message, date, is_read) VALUES (?, ?, ?)";
        try {
            PreparedStatement ps = conx.prepareStatement(req);
            ps.setString(1, n.getMessage());
            ps.setDate(2, new java.sql.Date(n.getDate().getTime()));
            ps.setBoolean(3, n.isIs_read());
            ps.executeUpdate();
            System.out.println("Notification Ajoutée !!");
        } catch (SQLException e) {
            System.err.println(e.getMessage());
        }
    }



    public List<Notification> getUnreadNotifications() {
        List<Notification> list = new ArrayList<>();

        try {
            String req = "SELECT * FROM notification WHERE is_read = FALSE";
            Statement st = conx.createStatement();
            ResultSet rs = st.executeQuery(req);
            while (rs.next()) {
                list.add(new Notification(rs.getInt("id"), rs.getString("message"),
                        rs.getDate("date"), rs.getBoolean("is_read")));
            }
        } catch (SQLException e) {
            System.err.println(e.getMessage());
        }
        return list;
    }

    public void markAllAsRead() {
        try {
            String req = "UPDATE notification SET is_read = TRUE WHERE is_read = FALSE";
            PreparedStatement pst = conx.prepareStatement(req);
            pst.executeUpdate();
            System.out.println("Marked all read !");
        } catch (SQLException e) {
            System.err.println(e.getMessage());
        }
    }

    public int getUnreadCount() {
        int count = 0;
        String sql = "SELECT COUNT(*) FROM notification WHERE is_read = FALSE";
        try {
            PreparedStatement pst = conx.prepareStatement(sql);
            ResultSet rs = pst.executeQuery();
            while (rs.next()) {
                count=rs.getInt(1);;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return count;
    }

    public List<Notification> getLastNotifications() {
        List<Notification> last_notif = new ArrayList<>();

        try {
            String req = "SELECT * FROM notification WHERE is_read = FALSE AND DATE(date) = CURDATE()";
            Statement st = conx.createStatement();
            ResultSet rs = st.executeQuery(req);
            while (rs.next()) {
                last_notif.add(new Notification(rs.getInt("id"), rs.getString("message"),
                        rs.getDate("date"), rs.getBoolean("is_read")));
            }
        } catch (SQLException e) {
            System.err.println(e.getMessage());
        }
        return last_notif;
    }

}

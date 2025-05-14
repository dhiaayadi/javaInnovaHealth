package service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import entite.Utilisateur;
import util.DataSource;
import entite.PasswordUtil;
import util.SessionManager;

import java.sql.*;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

public class UtilisateurService implements IUtilisateurService {

    private final DataSource dataSource = DataSource.getInstance();
    private final ObjectMapper objectMapper = new ObjectMapper();

    public DataSource getDataSource() {
        return dataSource;
    }

    public boolean insererUtilisateur(String email, String password, String nom, String prenom, int age, String type, String numeroTelephone, LocalDateTime created_at, boolean is_verified, boolean is_blocked, boolean is_active, boolean is_approved) {
        if (emailExiste(email)) {
            System.err.println("L'email " + email + " existe déjà.");
            return false;
        }

        String hashedPassword = PasswordUtil.hashPassword(password);
        if (hashedPassword == null) {
            System.err.println("Erreur lors du hachage du mot de passe.");
            return false;
        }

        Utilisateur utilisateur = new Utilisateur(0, nom, prenom, age, type, numeroTelephone, email, hashedPassword,is_blocked);
        List<String> roles = utilisateur.getRoles();

        String query = "INSERT INTO utilisateur (email, password, nom, prenom, age, type, numeroTelephone, created_at, roles, is_verified, is_blocked, is_active, is_approved) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = dataSource.getCnx();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, email);
            stmt.setString(2, hashedPassword);
            stmt.setString(3, nom);
            stmt.setString(4, prenom);
            stmt.setInt(5, age);
            stmt.setString(6, type);
            stmt.setString(7, numeroTelephone);
            stmt.setTimestamp(8, Timestamp.valueOf(created_at != null ? created_at : LocalDateTime.now()));
            stmt.setString(9, objectMapper.writeValueAsString(roles));
            stmt.setBoolean(10, is_verified);
            stmt.setBoolean(11, is_blocked);
            stmt.setBoolean(12, is_active);
            stmt.setBoolean(13, is_approved);

            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("Utilisateur inséré avec succès : " + email + ", Rôles : " + roles);
                return true;
            } else {
                System.err.println("Échec de l'insertion de l'utilisateur : " + email);
                return false;
            }
        } catch (SQLException e) {
            System.err.println("Erreur SQL lors de l'insertion de l'utilisateur : " + email);
            e.printStackTrace();
            return false;
        } catch (JsonProcessingException e) {
            System.err.println("Erreur lors de la conversion des rôles en JSON : " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    public boolean bloquerUtilisateur(int userId) {
        String query = "UPDATE utilisateur SET is_blocked = ? WHERE id = ?";
        try (Connection conn = DataSource.getInstance().getCnx();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setBoolean(1, true);
            stmt.setInt(2, userId);
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    public boolean debloquerUtilisateur(int userId) {
        String query = "UPDATE utilisateur SET is_blocked = ? WHERE id = ?";
        try (Connection conn = DataSource.getInstance().getCnx();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setBoolean(1, false);
            stmt.setInt(2, userId);
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean signup(Utilisateur utilisateur) {
        String sql = "INSERT INTO utilisateur (nom, prenom, age, type, numeroTelephone, email, password, is_verified, verification_code, created_at, roles, is_blocked, is_active, is_approved, has_face_data) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = dataSource.getCnx();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            String hashedPassword = PasswordUtil.hashPassword(utilisateur.getMotDePasse());
            utilisateur.setMotDePasse(hashedPassword);

            List<String> roles = utilisateur.getRoles();

            pstmt.setString(1, utilisateur.getNom());
            pstmt.setString(2, utilisateur.getPrenom());
            pstmt.setInt(3, utilisateur.getAge());
            pstmt.setString(4, utilisateur.getType());
            pstmt.setString(5, utilisateur.getNumeroTelephone());
            pstmt.setString(6, utilisateur.getEmail());
            pstmt.setString(7, hashedPassword);
            pstmt.setBoolean(8, utilisateur.isVerified());
            pstmt.setString(9, utilisateur.getVerificationCode());
            pstmt.setTimestamp(10, Timestamp.valueOf(utilisateur.getCreatedAt() != null ? utilisateur.getCreatedAt() : LocalDateTime.now()));
            pstmt.setString(11, objectMapper.writeValueAsString(roles));
            pstmt.setBoolean(12, utilisateur.isBlocked());
            pstmt.setBoolean(13, utilisateur.isActive());
            pstmt.setBoolean(14, utilisateur.isApproved());
            pstmt.setBoolean(15, utilisateur.hasFaceData()); // Ajout du champ has_face_data

            int rowsAffected = pstmt.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("Utilisateur inscrit avec succès : " + utilisateur.getEmail() + ", Rôles : " + roles);
                return true;
            }
            return false;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } catch (JsonProcessingException e) {
            System.err.println("Erreur lors de la conversion des rôles en JSON : " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    public boolean verifyUser(String email, String verificationCode) {
        String query = "UPDATE utilisateur SET is_verified = true, verification_code = NULL WHERE email = ? AND verification_code = ?";
        try (Connection conn = dataSource.getCnx();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, email);
            stmt.setString(2 ,verificationCode);
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean update(Utilisateur utilisateur) {
        String query = "UPDATE utilisateur SET nom = ?, prenom = ?, age = ?, numerotelephone = ?, type = ?, roles = ?, is_blocked = ?, is_active = ?, is_approved = ?, has_face_data = ? WHERE email = ?";
        try (Connection conn = dataSource.getCnx();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            List<String> roles = utilisateur.getRoles();

            stmt.setString(1, utilisateur.getNom());
            stmt.setString(2, utilisateur.getPrenom());
            stmt.setInt(3, utilisateur.getAge());
            stmt.setString(4, utilisateur.getNumeroTelephone());
            stmt.setString(5, utilisateur.getType());
            stmt.setString(6, objectMapper.writeValueAsString(roles));
            stmt.setBoolean(7, utilisateur.isBlocked());
            stmt.setBoolean(8, utilisateur.isActive());
            stmt.setBoolean(9, utilisateur.isApproved());
            stmt.setBoolean(10, utilisateur.hasFaceData()); // Ajout du champ has_face_data
            stmt.setString(11, utilisateur.getEmail());

            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } catch (JsonProcessingException e) {
            System.err.println("Erreur lors de la conversion des rôles en JSON : " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    public boolean modifierUtilisateur(Utilisateur utilisateur) {
        String query = "UPDATE utilisateur SET email = ?, nom = ?, prenom = ?, age = ?, type = ?, numeroTelephone = ?, roles = ?, is_blocked = ?, is_active = ?, is_approved = ?, has_face_data = ? WHERE id = ?";
        try (Connection conn = dataSource.getCnx();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            List<String> roles = utilisateur.getRoles();

            stmt.setString(1, utilisateur.getEmail());
            stmt.setString(2, utilisateur.getNom());
            stmt.setString(3, utilisateur.getPrenom());
            stmt.setInt(4, utilisateur.getAge());
            stmt.setString(5, utilisateur.getType());
            stmt.setString(6, utilisateur.getNumeroTelephone());
            stmt.setString(7, objectMapper.writeValueAsString(roles));
            stmt.setBoolean(8, utilisateur.isBlocked());
            stmt.setBoolean(9, utilisateur.isActive());
            stmt.setBoolean(10, utilisateur.isApproved());
            stmt.setBoolean(11, utilisateur.hasFaceData()); // Ajout du champ has_face_data
            stmt.setInt(12, utilisateur.getId());

            int rowsAffected = stmt.executeUpdate();
            Utilisateur currentUser = SessionManager.getCurrentUser();
            if (currentUser != null && currentUser.getId() == utilisateur.getId()) {
                SessionManager.setCurrentUser(utilisateur);
            }
            return rowsAffected > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } catch (JsonProcessingException e) {
            System.err.println("Erreur lors de la conversion des rôles en JSON : " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    public boolean supprimerUtilisateur(int id) {
        String selectEmailQuery = "SELECT email FROM utilisateur WHERE id = ?";
        String deleteResetCodesQuery = "DELETE FROM reset_codes WHERE email = ?";
        String deleteUtilisateurQuery = "DELETE FROM utilisateur WHERE id = ?";

        try (Connection conn = dataSource.getCnx()) {
            String email = null;
            try (PreparedStatement selectStmt = conn.prepareStatement(selectEmailQuery)) {
                selectStmt.setInt(1, id);
                try (ResultSet rs = selectStmt.executeQuery()) {
                    if (rs.next()) {
                        email = rs.getString("email");
                    } else {
                        return false;
                    }
                }
            }

            try (PreparedStatement deleteResetCodesStmt = conn.prepareStatement(deleteResetCodesQuery)) {
                deleteResetCodesStmt.setString(1, email);
                deleteResetCodesStmt.executeUpdate();
            }

            try (PreparedStatement deleteUtilisateurStmt = conn.prepareStatement(deleteUtilisateurQuery)) {
                deleteUtilisateurStmt.setInt(1, id);
                int rowsAffected = deleteUtilisateurStmt.executeUpdate();
                return rowsAffected > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public Utilisateur login(String email, String motDePasse) {
        String sql = "SELECT * FROM utilisateur WHERE email = ?";
        try (Connection conn = dataSource.getCnx();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, email);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    boolean isBlocked = rs.getBoolean("is_blocked");
                    boolean isActive = rs.getBoolean("is_active");
                    if (isBlocked) {
                        System.err.println("Utilisateur bloqué : " + email);
                        return null;
                    }
                    if (!isActive) {
                        System.err.println("Utilisateur inactif : " + email);
                        return null;
                    }

                    String hashedPassword = rs.getString("password");
                    if (PasswordUtil.checkPassword(motDePasse, hashedPassword)) {
                        Utilisateur utilisateur = new Utilisateur();
                        utilisateur.setId(rs.getInt("id"));
                        utilisateur.setNom(rs.getString("nom"));
                        utilisateur.setPrenom(rs.getString("prenom"));
                        utilisateur.setAge(rs.getInt("age"));
                        utilisateur.setType(rs.getString("type"));
                        utilisateur.setNumeroTelephone(rs.getString("numeroTelephone"));
                        utilisateur.setEmail(rs.getString("email"));
                        utilisateur.setMotDePasse(hashedPassword);
                        utilisateur.setVerified(rs.getBoolean("is_verified"));
                        utilisateur.setBlocked(isBlocked);
                        utilisateur.setActive(isActive);
                        utilisateur.setApproved(rs.getBoolean("is_approved"));
                        utilisateur.setHasFaceData(rs.getBoolean("has_face_data")); // Ajout du champ has_face_data

                        String rolesJson = rs.getString("roles");
                        if (rolesJson != null && !rolesJson.isEmpty()) {
                            String[] rolesArray = objectMapper.readValue(rolesJson, String[].class);
                            utilisateur.setRoles(Arrays.asList(rolesArray));
                        }

                        if (hashedPassword.startsWith("$2a$")) {
                            String newHashedPassword = PasswordUtil.hashPassword(motDePasse);
                            updatePassword(utilisateur.getId(), newHashedPassword);
                            utilisateur.setMotDePasse(newHashedPassword);
                        }

                        return utilisateur;
                    }
                }
            } catch (JsonProcessingException e) {
                throw new RuntimeException("Erreur lors de la lecture des rôles depuis JSON : " + e.getMessage(), e);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    private void updatePassword(int userId, String newHashedPassword) throws SQLException {
        String query = "UPDATE utilisateur SET password = ? WHERE id = ?";
        try (Connection conn = dataSource.getCnx();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, newHashedPassword);
            stmt.setInt(2, userId);
            stmt.executeUpdate();
        }
    }

    public boolean isUserVerified(String email) {
        String query = "SELECT is_verified FROM utilisateur WHERE email = ?";
        try (Connection conn = dataSource.getCnx();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, email);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getBoolean("is_verified");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean emailExiste(String email) {
        String query = "SELECT COUNT(*) FROM utilisateur WHERE email = ?";
        try (Connection conn = dataSource.getCnx();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, email);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public Utilisateur getUtilisateurByEmail(String email) {
        String query = "SELECT * FROM utilisateur WHERE email = ?";
        try (Connection conn = dataSource.getCnx();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, email);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                Utilisateur utilisateur = new Utilisateur();
                utilisateur.setId(rs.getInt("id"));
                utilisateur.setNom(rs.getString("nom"));
                utilisateur.setPrenom(rs.getString("prenom"));
                utilisateur.setAge(rs.getInt("age"));
                utilisateur.setType(rs.getString("type"));
                utilisateur.setNumeroTelephone(rs.getString("numeroTelephone"));
                utilisateur.setEmail(rs.getString("email"));
                utilisateur.setMotDePasse(rs.getString("password"));
                utilisateur.setVerified(rs.getBoolean("is_verified"));
                utilisateur.setBlocked(rs.getBoolean("is_blocked"));
                utilisateur.setActive(rs.getBoolean("is_active"));
                utilisateur.setApproved(rs.getBoolean("is_approved"));
                utilisateur.setHasFaceData(rs.getBoolean("has_face_data")); // Ajout du champ has_face_data

                String rolesJson = rs.getString("roles");
                if (rolesJson != null && !rolesJson.isEmpty()) {
                    String[] rolesArray = objectMapper.readValue(rolesJson, String[].class);
                    utilisateur.setRoles(Arrays.asList(rolesArray));
                }
                return utilisateur;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } catch (JsonProcessingException e) {
            System.err.println("Erreur lors de la lecture des rôles depuis JSON : " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }
    // Récupérer tous les utilisateurs
    public List<Utilisateur> getAllUtilisateurs() {
        List<Utilisateur> utilisateurs = new ArrayList<>();
        String query = "SELECT * FROM utilisateur";
        try (Connection conn = dataSource.getCnx();
             Statement statement = conn.createStatement();
             ResultSet resultSet = statement.executeQuery(query)) {
            while (resultSet.next()) {
                Utilisateur utilisateur = new Utilisateur();
                utilisateur.setId(resultSet.getInt("id"));
                utilisateur.setPrenom(resultSet.getString("prenom"));
                utilisateur.setNom(resultSet.getString("nom"));
                utilisateur.setAge(resultSet.getInt("age"));
                utilisateur.setNumeroTelephone(resultSet.getString("numerotelephone"));
                utilisateur.setType(resultSet.getString("type"));
                utilisateur.setEmail(resultSet.getString("email"));
                utilisateur.setMotDePasse(resultSet.getString("password"));
                utilisateur.setBlocked(resultSet.getBoolean("is_blocked"));
                utilisateur.setHasFaceData(resultSet.getBoolean("has_face_data"));
                utilisateurs.add(utilisateur);
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de la récupération de tous les utilisateurs : " + e.getMessage());
        }
        return utilisateurs;
    }


    public String getUserType(String email) {
        if (email == null || email.trim().isEmpty()) {
            return null;
        }

        String query = "SELECT type FROM utilisateur WHERE email = ?";
        try (Connection conn = dataSource.getCnx();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, email);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                String userType = rs.getString("type");
                if (userType == null) {
                    System.err.println("Le type est NULL pour l'utilisateur : " + email);
                    return null;
                }
                return userType.trim();
            } else {
                System.out.println("Utilisateur non trouvé : " + email);
                return null;
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de la récupération du type pour : " + email);
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public boolean isSessionActive() {
        return SessionManager.getCurrentUser() != null;
    }

    @Override
    public void logout() {
        SessionManager.clearSession();
    }

    public String genererCodeReinitialisation(String email) {
        String code = UUID.randomUUID().toString();
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime expiresAt = now.plus(15, ChronoUnit.MINUTES);

        String query = "INSERT INTO reset_codes (email, code, expires_at) VALUES (?, ?, ?)";
        try (Connection conn = dataSource.getCnx();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, email);
            stmt.setString(2, code);
            stmt.setTimestamp(3, java.sql.Timestamp.valueOf(expiresAt));
            stmt.executeUpdate();
            return code;
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    public boolean verifierCodeReinitialisation(String email, String code) {
        String query = "SELECT expires_at, used FROM reset_codes WHERE email = ? AND code = ? AND used = FALSE";
        try (Connection conn = dataSource.getCnx();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, email);
            stmt.setString(2, code);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                LocalDateTime expiresAt = rs.getTimestamp("expires_at").toLocalDateTime();
                if (LocalDateTime.now().isBefore(expiresAt)) {
                    return true;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public void marquerCodeCommeUtilise(String email, String code) {
        String query = "UPDATE reset_codes SET used = TRUE WHERE email = ? AND code = ?";
        try (Connection conn = dataSource.getCnx();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, email);
            stmt.setString(2, code);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public boolean mettreAJourMotDePasse(String email, String nouveauMotDePasse) {
        String hashedPassword = PasswordUtil.hashPassword(nouveauMotDePasse);
        if (hashedPassword == null) {
            System.err.println("Erreur lors du hachage du mot de passe.");
            return false;
        }

        String query = "UPDATE utilisateur SET password = ? WHERE email = ?";
        try (Connection conn = dataSource.getCnx();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, hashedPassword);
            stmt.setString(2, email);
            int rows = stmt.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
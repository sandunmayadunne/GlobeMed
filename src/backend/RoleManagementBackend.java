package backend;

import java.sql.*;
import java.util.*;
import globemed.database.DBConnection;

interface PermissionComponent {
    boolean hasPermission(String permission);
    String getPermissionsString();
}

class PermissionLeaf implements PermissionComponent {
    private String permissionName;
    
    public PermissionLeaf(String permissionName) {
        this.permissionName = permissionName;
    }
    
    @Override
    public boolean hasPermission(String permission) {
        return this.permissionName.equalsIgnoreCase(permission);
    }
    
    @Override
    public String getPermissionsString() {
        return permissionName;
    }
}

class RoleComposite implements PermissionComponent {
    private String roleName;
    private List<PermissionComponent> permissions;
    
    public RoleComposite(String roleName) {
        this.roleName = roleName;
        this.permissions = new ArrayList<>();
    }
    
    public void addPermission(PermissionComponent permission) {
        permissions.add(permission);
    }
    
    @Override
    public boolean hasPermission(String permission) {
        for (PermissionComponent comp : permissions) {
            if (comp.hasPermission(permission)) {
                return true;
            }
        }
        return false;
    }
    
    @Override
    public String getPermissionsString() {
        List<String> permissionNames = new ArrayList<>();
        for (PermissionComponent comp : permissions) {
            permissionNames.add(comp.getPermissionsString());
        }
        return String.join(", ", permissionNames);
    }
    
    public String getRoleName() {
        return roleName;
    }
}

public class RoleManagementBackend {
    private Map<String, RoleComposite> roles;
    private Map<Integer, String> medicalStaffTypes;
    private Map<Integer, String> genders;
    
    public RoleManagementBackend() {
        roles = new HashMap<>();
        medicalStaffTypes = new HashMap<>();
        genders = new HashMap<>();
        loadDataFromDatabase();
    }
    
    private void loadDataFromDatabase() {
        loadMedicalStaffTypes();
        loadGenders();
        loadRolesAndPermissions();
    }
    
    private void loadMedicalStaffTypes() {
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = DBConnection.getConnection();
            String sql = "SELECT id, type_name FROM medicalstaff_type";
            stmt = conn.prepareStatement(sql);
            rs = stmt.executeQuery();
            
            while (rs.next()) {
                medicalStaffTypes.put(rs.getInt("id"), rs.getString("type_name"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            closeResources(conn, stmt, rs);
        }
    }
    
    private void loadGenders() {
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = DBConnection.getConnection();
            String sql = "SELECT id, name FROM gender";
            stmt = conn.prepareStatement(sql);
            rs = stmt.executeQuery();
            
            while (rs.next()) {
                genders.put(rs.getInt("id"), rs.getString("name"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            closeResources(conn, stmt, rs);
        }
    }
    
    private void loadRolesAndPermissions() {
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = DBConnection.getConnection();
            String sql = "SELECT mt.id, mt.type_name, p.name as permission_name " +
                         "FROM medicalstaff_type mt " +
                         "LEFT JOIN permission_has_medicalstaff_type phmt ON mt.id = phmt.medicalstaff_type_id " +
                         "LEFT JOIN permission p ON phmt.permission_permission_id = p.permission_id " +
                         "ORDER BY mt.id";
            stmt = conn.prepareStatement(sql);
            rs = stmt.executeQuery();
            
            int currentTypeId = -1;
            RoleComposite currentRole = null;
            
            while (rs.next()) {
                int typeId = rs.getInt("id");
                String typeName = rs.getString("type_name");
                String permissionName = rs.getString("permission_name");
                
                if (currentTypeId != typeId) {
                    if (currentRole != null) {
                        roles.put(currentRole.getRoleName(), currentRole);
                    }
                    currentRole = new RoleComposite(typeName);
                    currentTypeId = typeId;
                }
                
                if (permissionName != null) {
                    currentRole.addPermission(new PermissionLeaf(permissionName));
                }
            }
            
            if (currentRole != null) {
                roles.put(currentRole.getRoleName(), currentRole);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            closeResources(conn, stmt, rs);
        }
    }
    
    public Map<Integer, String> getMedicalStaffTypes() {
        return medicalStaffTypes;
    }
    
    public Map<Integer, String> getGenders() {
        return genders;
    }
    
    public String getUsernamePrefix(String staffType) {
        switch (staffType.toLowerCase()) {
            case "admin": return "A-";
            case "administrator": return "A-";
            case "doctor": return "D-";
            case "nurse": return "N-";
            case "pharmacist": return "Ph-";
            default: return "";
        }
    }
    
    public boolean addMedicalStaff(String username, String password, String fullName, 
                                  int medicalStaffTypeId, int genderId) {
        Connection conn = null;
        PreparedStatement stmt = null;
        
        try {
            conn = DBConnection.getConnection();
            String sql = "INSERT INTO medicalstaff (username, password, full_name, medicalstaff_type_id, gender_id) " +
                         "VALUES (?, ?, ?, ?, ?)";
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, username);
            stmt.setString(2, password);
            stmt.setString(3, fullName);
            stmt.setInt(4, medicalStaffTypeId);
            stmt.setInt(5, genderId);
            
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            closeResources(conn, stmt, null);
        }
    }
    
    public List<Map<String, String>> getAllMedicalStaff() {
        List<Map<String, String>> staffList = new ArrayList<>();
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = DBConnection.getConnection();
            String sql = "SELECT m.username, m.full_name, mt.type_name, g.name as gender_name " +
                         "FROM medicalstaff m " +
                         "JOIN medicalstaff_type mt ON m.medicalstaff_type_id = mt.id " +
                         "JOIN gender g ON m.gender_id = g.id " +
                         "ORDER BY m.username";
            stmt = conn.prepareStatement(sql);
            rs = stmt.executeQuery();
            
            while (rs.next()) {
                Map<String, String> staff = new HashMap<>();
                staff.put("username", rs.getString("username"));
                staff.put("full_name", rs.getString("full_name"));
                staff.put("type_name", rs.getString("type_name"));
                staff.put("gender_name", rs.getString("gender_name"));
                staffList.add(staff);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            closeResources(conn, stmt, rs);
        }
        
        return staffList;
    }
    
    public List<Map<String, String>> searchMedicalStaff(String searchTerm) {
        List<Map<String, String>> staffList = new ArrayList<>();
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = DBConnection.getConnection();
            String sql = "SELECT m.username, m.full_name, mt.type_name, g.name as gender_name " +
                         "FROM medicalstaff m " +
                         "JOIN medicalstaff_type mt ON m.medicalstaff_type_id = mt.id " +
                         "JOIN gender g ON m.gender_id = g.id " +
                         "WHERE m.username LIKE ? OR m.full_name LIKE ? OR mt.type_name LIKE ? OR g.name LIKE ? " +
                         "ORDER BY m.username";
            stmt = conn.prepareStatement(sql);
            String likeTerm = "%" + searchTerm + "%";
            stmt.setString(1, likeTerm);
            stmt.setString(2, likeTerm);
            stmt.setString(3, likeTerm);
            stmt.setString(4, likeTerm);
            
            rs = stmt.executeQuery();
            
            while (rs.next()) {
                Map<String, String> staff = new HashMap<>();
                staff.put("username", rs.getString("username"));
                staff.put("full_name", rs.getString("full_name"));
                staff.put("type_name", rs.getString("type_name"));
                staff.put("gender_name", rs.getString("gender_name"));
                staffList.add(staff);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            closeResources(conn, stmt, rs);
        }
        
        return staffList;
    }
    
    public List<Map<String, String>> getRolePermissions() {
        List<Map<String, String>> rolePermissions = new ArrayList<>();
        
        for (RoleComposite role : roles.values()) {
            Map<String, String> rolePerm = new HashMap<>();
            rolePerm.put("role", role.getRoleName());
            rolePerm.put("permissions", role.getPermissionsString());
            rolePermissions.add(rolePerm);
        }
        
        return rolePermissions;
    }
    
    public boolean checkPermission(String roleName, String permission) {
        RoleComposite role = roles.get(roleName);
        if (role != null) {
            return role.hasPermission(permission);
        }
        return false; 
    }
    
    private void closeResources(Connection conn, PreparedStatement stmt, ResultSet rs) {
        try {
            if (rs != null) rs.close();
            if (stmt != null) stmt.close();
            if (conn != null) DBConnection.closeConnection(conn);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
package Controller;

import DatabaseConnect.DatabaseConnection;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class LoginController {

    @FXML
    private TextField txtUsername;

    @FXML
    private PasswordField txtPassword;

    // --- XỬ LÝ ĐĂNG NHẬP ---
    @FXML
    void handleLogin(ActionEvent event) {
        String user = txtUsername.getText();
        String pass = txtPassword.getText();

        if (user.isEmpty() || pass.isEmpty()) {
            thongBao("Cảnh báo", "Vui lòng nhập đầy đủ thông tin!", Alert.AlertType.WARNING);
            return;
        }

        // GỌI HÀM LẤY QUYỀN TỪ DATABASE (Thay vì chỉ kiểm tra đúng sai)
        String currentRole = getRoleFromDatabase(user, pass);

        if (currentRole != null) { // Khác null nghĩa là đăng nhập thành công
            // Lưu session người dùng với QUYỀN THẬT
            try {
                Model.AccountManager.setInfo(user, currentRole);
                System.out.println("Đăng nhập thành công! Xin chào " + currentRole + ": " + user);
            } catch (Exception e) {
                System.out.println("Chưa có AccountManager, bỏ qua bước lưu session.");
            }

            thongBao("Thành công", "Đăng nhập thành công!", Alert.AlertType.INFORMATION);
            chuyenManHinh(event, "/View/Dashboard.fxml", "Quản lý thư viện");
        } else {
            thongBao("Thất bại", "Sai tài khoản hoặc mật khẩu!", Alert.AlertType.ERROR);
        }
    }

    // --- CHUYỂN SANG ĐĂNG KÝ ---
    @FXML
    void navToSignup(ActionEvent event) {
        chuyenManHinh(event, "/View/SignUp.fxml", "Đăng Ký Tài Khoản");
    }

    @FXML
    public void Signup(ActionEvent event) {
        navToSignup(event);
    }

    // --- CHUYỂN SANG QUÊN MẬT KHẨU ---
    @FXML
    void chuyenQuenMatKhau(ActionEvent event) {
        chuyenManHinh(event, "/View/ForgotPass.fxml", "Khôi phục mật khẩu");
    }

    // --- LOGIC LẤY QUYỀN TỪ DATABASE (MỚI) ---
    // Hàm này trả về String (Tên quyền) nếu đúng, trả về null nếu sai
    private String getRoleFromDatabase(String username, String password) {
        Connection conn = DatabaseConnection.getConnection();
        if (conn == null) return null;

        try {

            String matKhauMaHoa = SecurityUtils.hashPassword(password);

            String sql = "SELECT Quyen FROM TaiKhoan WHERE TenDangNhap = ? AND MatKhau = ?";
            PreparedStatement pst = conn.prepareStatement(sql);
            pst.setString(1, username);
            pst.setString(2, matKhauMaHoa);

            ResultSet rs = pst.executeQuery();

            if (rs.next()) {

                String role = rs.getString("Quyen");
                conn.close();
                return role; // Trả về quyền tìm được
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }


    private void chuyenManHinh(ActionEvent event, String fxmlPath, String title) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent root = loader.load();

            Stage stage = (Stage)((Node)event.getSource()).getScene().getWindow();

            stage.setScene(new Scene(root));
            stage.setTitle(title);
            stage.centerOnScreen();
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            thongBao("Lỗi", "Không tìm thấy file giao diện: " + fxmlPath, Alert.AlertType.ERROR);
        }
    }

    private void thongBao(String title, String content, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
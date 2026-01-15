package Controller;

import DatabaseConnect.DatabaseConnection;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;

public class SignUpController {

    @FXML private TextField txtUserSU;
    @FXML private PasswordField txtPassSU;
    @FXML private PasswordField txtPassConfirm;
    @FXML private TextField txtEmailSU;
    @FXML private TextField txtPhoneSU;

    @FXML
    void handleSignup(ActionEvent event) {
        String user = txtUserSU.getText();
        String pass = txtPassSU.getText();
        String confirm = txtPassConfirm.getText();
        String email = txtEmailSU.getText(); // Nếu để trống, giá trị này là ""
        String phone = txtPhoneSU.getText();


        if (user.isEmpty() || pass.isEmpty()) {
            thongBao("Cảnh báo", "Vui lòng nhập Tên đăng nhập và Mật khẩu!", Alert.AlertType.WARNING);
            return;
        }

        if (!pass.equals(confirm)) {
            thongBao("Lỗi", "Mật khẩu nhập lại không khớp!", Alert.AlertType.ERROR);
            return;
        }

        // 3. Gọi hàm đăng ký
        if (registerUser(user, pass, email, phone)) {
            thongBao("Thành công", "Đăng ký thành công! Vui lòng đăng nhập.", Alert.AlertType.INFORMATION);
            backToLogin(event);
        } else {
            thongBao("Lỗi", "Tên đăng nhập đã tồn tại hoặc lỗi kết nối!", Alert.AlertType.ERROR);
        }
    }

    @FXML
    void backToLogin(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/View/Login.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage)((javafx.scene.Node)event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.centerOnScreen();
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }


    private boolean registerUser(String user, String pass, String email, String phone) {
        Connection conn = DatabaseConnection.getConnection();
        if (conn == null) return false;
        try {
            String sql = "INSERT INTO TaiKhoan (TenDangNhap, MatKhau, Email, SoDienThoai, Quyen) VALUES (?, ?, ?, ?, ?)";
            PreparedStatement pst = conn.prepareStatement(sql);

            pst.setString(1, user);

            // Mã hóa mật khẩu
            String matKhauMaHoa = SecurityUtils.hashPassword(pass);
            pst.setString(2, matKhauMaHoa);

            pst.setString(3, email); // Có thể là chuỗi rỗng ""
            pst.setString(4, phone);
            pst.setString(5, "User");

            return pst.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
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
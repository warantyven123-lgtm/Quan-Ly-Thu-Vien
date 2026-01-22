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

public class ForgotPassController {

    @FXML private TextField txtUserFP;
    @FXML private TextField txtPhoneFP;
    @FXML private PasswordField txtNewPass;

    @FXML
    void handleResetPassword(ActionEvent event) {
        String user = txtUserFP.getText();
        String phone = txtPhoneFP.getText();
        String newPass = txtNewPass.getText();

        if (user.isEmpty() || phone.isEmpty() || newPass.isEmpty()) {
            thongBao("Cảnh báo", "Vui lòng nhập đầy đủ thông tin!", Alert.AlertType.WARNING);
                    return;
        }

        if (kiemTraThongTin(user, phone)) {
            doiMatKhau(user, newPass);
            thongBao("Thành công", "Đổi mật khẩu thành công! Vui lòng đăng nhập lại.", Alert.AlertType.INFORMATION);
            handleBack(event);
        } else {
            thongBao("Lỗi", "Tên đăng nhập hoặc Số điện thoại không đúng!", Alert.AlertType.ERROR);
        }
    }

    private boolean kiemTraThongTin(String user, String phone) {
        Connection conn = DatabaseConnection.getConnection();
        String sql = "SELECT * FROM TaiKhoan WHERE TenDangNhap = ? AND SoDienThoai = ?";
        try {
            PreparedStatement pst = conn.prepareStatement(sql);
            pst.setString(1, user);
            pst.setString(2, phone);
            ResultSet rs = pst.executeQuery();
            boolean tonTai = rs.next();
            conn.close();
            return tonTai;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    private void doiMatKhau(String user, String newPass) {
        Connection conn = DatabaseConnection.getConnection();
        String sql = "UPDATE TaiKhoan SET MatKhau = ? WHERE TenDangNhap = ?";
        try {
            PreparedStatement pst = conn.prepareStatement(sql);
            String matKhauMaHoa = SecurityUtils.hashPassword(newPass);
            pst.setString(1, matKhauMaHoa);
            pst.setString(2, user);
            pst.executeUpdate();
            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    void handleBack(ActionEvent event) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/View/Login.fxml"));
            Stage stage = (Stage)((Node)event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.centerOnScreen();
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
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
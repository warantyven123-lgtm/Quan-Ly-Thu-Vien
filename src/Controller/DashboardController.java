package Controller;

import Model.Book;
import DatabaseConnect.DatabaseConnection;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import java.io.IOException;
import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ResourceBundle;

public class DashboardController implements Initializable {

    @FXML private TableView<Book> tableSach;
    @FXML private TableColumn<Book, Integer> colMaSach;
    @FXML private TableColumn<Book, String> colTenSach;
    @FXML private TableColumn<Book, String> colTacGia;
    @FXML private TableColumn<Book, Integer> colNamXB;

    @FXML private TextField txtTenSach;
    @FXML private TextField txtTacGia;
    @FXML private TextField txtNamXB;
    @FXML private TextField txtTimKiem;

    @FXML private Button btnThem;
    @FXML private Button btnSua;
    @FXML private Button btnXoa;

    @FXML private Button btnMenuDocGia;

    private ObservableList<Book> bookList;

    @Override
    public void initialize(URL location, ResourceBundle resources) {

        checkRoleAndDisableButtons();


        showBooks();

        tableSach.setOnMouseClicked(event -> {
            Book selectedBook = tableSach.getSelectionModel().getSelectedItem();
            if (selectedBook != null) {
                txtTenSach.setText(selectedBook.getTitle());
                txtTacGia.setText(selectedBook.getAuthor());
                txtNamXB.setText(String.valueOf(selectedBook.getYear()));
            }
        });

        if (txtTimKiem != null) {
            txtTimKiem.setOnAction(event -> timKiemSach());
        }
    }

    private void checkRoleAndDisableButtons() {
        try {

            String role = Model.AccountManager.getCurrentRole();
            System.out.println("Quyền hiện tại: " + role);

            if (role != null && (role.equalsIgnoreCase("User") || role.equalsIgnoreCase("DocGia"))) {
                if (btnThem != null) btnThem.setDisable(true);
                if (btnSua != null) btnSua.setDisable(true);
                if (btnXoa != null) btnXoa.setDisable(true);

                if (btnMenuDocGia != null) {
                    btnMenuDocGia.setVisible(false);
                    btnMenuDocGia.setManaged(false);
                }
            }
        } catch (Exception e) {
            System.out.println("Lỗi kiểm tra quyền: " + e.getMessage());
        }
    }

    @FXML public void hienThiDocGia(ActionEvent event) { chuyenManHinh(event, "/View/QuanLyDocGia.fxml", "Quản Lý Độc Giả"); }
    @FXML public void hienThiMuonTra(ActionEvent event) { chuyenManHinh(event, "/View/MuonTra.fxml", "Quản Lý Mượn Trả"); }
    @FXML public void dangXuat(ActionEvent event) { chuyenManHinh(event, "/View/Login.fxml", "Đăng Nhập"); }

    private void chuyenManHinh(ActionEvent event, String path, String title) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource(path));
            Stage stage = (Stage)((Node)event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle(title);
            stage.centerOnScreen();
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void showBooks() {
        ObservableList<Book> list = FXCollections.observableArrayList();
        try {
            Connection conn = DatabaseConnection.getConnection();
            String query = "SELECT * FROM Sach";
            ResultSet rs = conn.createStatement().executeQuery(query);
            while (rs.next()) {
                list.add(new Book(
                        rs.getInt("MaSach"),
                        rs.getString("TenSach"),
                        rs.getString("TacGia"),
                        rs.getInt("NamXuatBan")
                ));
            }
            conn.close();
        } catch (Exception e) { e.printStackTrace(); }

        colMaSach.setCellValueFactory(new PropertyValueFactory<>("id"));
        colTenSach.setCellValueFactory(new PropertyValueFactory<>("title"));
        colTacGia.setCellValueFactory(new PropertyValueFactory<>("author"));
        colNamXB.setCellValueFactory(new PropertyValueFactory<>("year"));
        tableSach.setItems(list);
    }

    @FXML
    public void timKiemSach() {
        String tuKhoa = txtTimKiem.getText().trim();
        if (tuKhoa.isEmpty()) { showBooks(); return; }

        ObservableList<Book> searchList = FXCollections.observableArrayList();
        try {
            Connection conn = DatabaseConnection.getConnection();
            String query = "SELECT * FROM Sach WHERE TenSach LIKE ? OR TacGia LIKE ?";
            PreparedStatement ps = conn.prepareStatement(query);
            String pattern = "%" + tuKhoa + "%";
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                searchList.add(new Book(
                        rs.getInt("MaSach"),
                        rs.getString("TenSach"),
                        rs.getString("TacGia"),
                        rs.getInt("NamXuatBan")
                ));
            }
            conn.close();
            tableSach.setItems(searchList);
        } catch (Exception e) { e.printStackTrace(); }
    }

    @FXML
    public void themSach() {
        if(kiemTraNhap()) return;

        int namXB;
        try {
            namXB = Integer.parseInt(txtNamXB.getText().trim());
        } catch (NumberFormatException e) {
            thongBao("Lỗi", "Năm xuất bản phải là một con số (Ví dụ: 2024)!");
            return;
        }

        String query = "INSERT INTO Sach (TenSach, TacGia, NamXuatBan) VALUES (?, ?, ?)";
        try {
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(query);
            ps.setString(1, txtTenSach.getText());
            ps.setString(2, txtTacGia.getText());
            ps.setInt(3, namXB);

            ps.executeUpdate();
            showBooks();
            clearFields();
            thongBao("Thành công", "Đã thêm sách mới!");
            conn.close();
        } catch (Exception e) { e.printStackTrace(); }
    }

    @FXML
    public void suaSach() {
        Book selectedBook = tableSach.getSelectionModel().getSelectedItem();
        if (selectedBook == null) { thongBao("Lỗi", "Vui lòng chọn sách cần sửa!"); return; }
        if(kiemTraNhap()) return;

        int namXB;
        try {
            namXB = Integer.parseInt(txtNamXB.getText().trim());
        } catch (NumberFormatException e) {
            thongBao("Lỗi", "Năm xuất bản phải là số!");
            return;
        }

        String query = "UPDATE Sach SET TenSach = ?, TacGia = ?, NamXuatBan = ? WHERE MaSach = ?";
        try {
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(query);
            ps.setString(1, txtTenSach.getText());
            ps.setString(2, txtTacGia.getText());
            ps.setInt(3, namXB);
            ps.setInt(4, selectedBook.getId());

            ps.executeUpdate();
            showBooks();
            clearFields();
            thongBao("Thành công", "Đã cập nhật sách!");
            conn.close();
        } catch (Exception e) { e.printStackTrace(); }
    }

    @FXML
    public void xoaSach() {
        Book selectedBook = tableSach.getSelectionModel().getSelectedItem();
        if (selectedBook == null) { thongBao("Lỗi", "Vui lòng chọn sách cần xóa!"); return; }

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "Bạn có chắc chắn muốn xóa?", ButtonType.YES, ButtonType.NO);
        if (alert.showAndWait().orElse(ButtonType.NO) == ButtonType.YES) {
            try {
                Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement("DELETE FROM Sach WHERE MaSach = ?");
                ps.setInt(1, selectedBook.getId());
                ps.executeUpdate();
                showBooks();
                clearFields();
                thongBao("Thành công", "Đã xóa sách!");
                conn.close();
            } catch (Exception e) { e.printStackTrace(); }
        }
    }

    public void clearFields() {
        txtTenSach.setText("");
        txtTacGia.setText("");
        txtNamXB.setText("");
    }

    private boolean kiemTraNhap() {
        if (txtTenSach.getText().isEmpty() || txtTacGia.getText().isEmpty() || txtNamXB.getText().isEmpty()) {
            thongBao("Cảnh báo", "Vui lòng nhập đầy đủ thông tin!");
            return true;
        }
        return false;
    }

    private void thongBao(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
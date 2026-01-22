package Controller;

import DatabaseConnect.DatabaseConnection;
import Model.DocGia;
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
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.util.ResourceBundle;

public class QuanLyDocGiaController implements Initializable {


    @FXML
    private TextField txtTen;
    @FXML
    private TextField txtSDT;
    @FXML
    private DatePicker dpNgaySinh;
    @FXML
    private TextField txtTimKiem;

    @FXML
    private TableView<DocGia> tableDocGia;
    @FXML
    private TableColumn<DocGia, Integer> colMa;
    @FXML
    private TableColumn<DocGia, String> colTen;
    @FXML
    private TableColumn<DocGia, String> colSDT;
    @FXML
    private TableColumn<DocGia, Date> colNgaySinh;


    @FXML
    private Button btnThem;
    @FXML
    private Button btnSua;
    @FXML
    private Button btnXoa;


    private ObservableList<DocGia> listDocGia;

    @Override
    public void initialize(URL location, ResourceBundle resources) {


        checkRoleAndDisableButtons();


        colMa.setCellValueFactory(new PropertyValueFactory<>("maDocGia"));
        colTen.setCellValueFactory(new PropertyValueFactory<>("tenDocGia"));
        colSDT.setCellValueFactory(new PropertyValueFactory<>("soDienThoai"));
        colNgaySinh.setCellValueFactory(new PropertyValueFactory<>("ngaySinh"));

        loadData();

        tableDocGia.setOnMouseClicked(event -> {
            DocGia selected = tableDocGia.getSelectionModel().getSelectedItem();
            if (selected != null) {
                txtTen.setText(selected.getTenDocGia());
                txtSDT.setText(selected.getSoDienThoai());
                if (selected.getNgaySinh() != null) {
                    dpNgaySinh.setValue(selected.getNgaySinh().toLocalDate());
                } else {
                    dpNgaySinh.setValue(null);
                }
            }
        });


        if (txtTimKiem != null) {
            txtTimKiem.setOnAction(event -> timKiemDocGia());
        }
    }

    private void checkRoleAndDisableButtons() {
        try {

            String role = Model.AccountManager.getCurrentRole();


            if (role != null && (role.equalsIgnoreCase("User") || role.equalsIgnoreCase("DocGia"))) {
                if (btnThem != null) btnThem.setDisable(true);
                if (btnSua != null) btnSua.setDisable(true);
                if (btnXoa != null) btnXoa.setDisable(true);
            }
        } catch (Exception e) {
            System.out.println("Lỗi check quyền bên Độc giả: " + e.getMessage());
        }
    }


    private void loadData() {
        listDocGia = FXCollections.observableArrayList();
        try {
            Connection conn = DatabaseConnection.getConnection();
            String sql = "SELECT * FROM DocGia";
            ResultSet rs = conn.createStatement().executeQuery(sql);
            while (rs.next()) {
                listDocGia.add(new DocGia(
                        rs.getInt("MaDocGia"),
                        rs.getString("TenDocGia"),
                        rs.getString("SoDienThoai"),
                        rs.getDate("NgaySinh")
                ));
            }
            tableDocGia.setItems(listDocGia);
            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    @FXML
    public void timKiemDocGia() {
        String tuKhoa = txtTimKiem.getText().trim();
        if (tuKhoa.isEmpty()) {
            loadData();
            return;
        }

        listDocGia = FXCollections.observableArrayList();
        try {
            Connection conn = DatabaseConnection.getConnection();
            String sql = "SELECT * FROM DocGia WHERE TenDocGia LIKE ? OR SoDienThoai LIKE ?";
            PreparedStatement pst = conn.prepareStatement(sql);
            String pattern = "%" + tuKhoa + "%";
            pst.setString(1, pattern);
            pst.setString(2, pattern);

            ResultSet rs = pst.executeQuery();
            while (rs.next()) {
                listDocGia.add(new DocGia(
                        rs.getInt("MaDocGia"),
                        rs.getString("TenDocGia"),
                        rs.getString("SoDienThoai"),
                        rs.getDate("NgaySinh")
                ));
            }
            tableDocGia.setItems(listDocGia);
            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    void themDocGia(ActionEvent event) {
        if (kiemTraNhap()) return; // Thêm check rỗng

        try {
            Connection conn = DatabaseConnection.getConnection();
            String sql = "INSERT INTO DocGia (TenDocGia, SoDienThoai, NgaySinh) VALUES (?, ?, ?)";
            PreparedStatement pst = conn.prepareStatement(sql);
            pst.setString(1, txtTen.getText());
            pst.setString(2, txtSDT.getText());
            pst.setDate(3, Date.valueOf(dpNgaySinh.getValue()));

            pst.executeUpdate();
            thongBao("Thành công", "Đã thêm độc giả mới!");
            loadData();
            lamMoi();
            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
            thongBao("Lỗi", "Lỗi SQL: " + e.getMessage());
        }
    }

    @FXML
    void suaDocGia(ActionEvent event) {
        DocGia selected = tableDocGia.getSelectionModel().getSelectedItem();
        if (selected == null) {
            thongBao("Lỗi", "Vui lòng chọn độc giả cần sửa!");
            return;
        }
        if (kiemTraNhap()) return;

        try {
            Connection conn = DatabaseConnection.getConnection();
            String sql = "UPDATE DocGia SET TenDocGia=?, SoDienThoai=?, NgaySinh=? WHERE MaDocGia=?";
            PreparedStatement pst = conn.prepareStatement(sql);
            pst.setString(1, txtTen.getText());
            pst.setString(2, txtSDT.getText());
            LocalDate ngayMoi = dpNgaySinh.getValue();
            pst.setDate(3, ngayMoi != null ? Date.valueOf(ngayMoi) : selected.getNgaySinh());
            pst.setInt(4, selected.getMaDocGia());

            pst.executeUpdate();
            thongBao("Thành công", "Đã cập nhật thông tin!");
            loadData();
            lamMoi();
            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    void xoaDocGia(ActionEvent event) {
        DocGia selected = tableDocGia.getSelectionModel().getSelectedItem();
        if (selected == null) {
            thongBao("Lỗi", "Vui lòng chọn dòng cần xóa!");
            return;
        }

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "Bạn có chắc muốn xóa?", ButtonType.YES, ButtonType.NO);
        if (alert.showAndWait().orElse(ButtonType.NO) == ButtonType.YES) {
            try {
                Connection conn = DatabaseConnection.getConnection();
                String sql = "DELETE FROM DocGia WHERE MaDocGia=?";
                PreparedStatement pst = conn.prepareStatement(sql);
                pst.setInt(1, selected.getMaDocGia());

                pst.executeUpdate();
                thongBao("Thành công", "Đã xóa!");
                loadData();
                lamMoi();
                conn.close();
            } catch (Exception e) {
                thongBao("Lỗi", "Không thể xóa (Độc giả này đang mượn sách!)");
            }
        }
    }

    @FXML
    void lamMoi() {
        txtTen.clear();
        txtSDT.clear();
        dpNgaySinh.setValue(null);
    }


    private boolean kiemTraNhap() {
        if (txtTen.getText().isEmpty() || dpNgaySinh.getValue() == null) {
            thongBao("Cảnh báo", "Vui lòng nhập Tên và chọn Ngày sinh!");
            return true;
        }
        return false;
    }

    @FXML
    public void hienThiSach(ActionEvent event) {
        chuyenManHinh(event, "/View/Dashboard.fxml");
    }

    @FXML
    public void hienThiMuonTra(ActionEvent event) {
        chuyenManHinh(event, "/View/MuonTra.fxml");
    }

    @FXML
    public void dangXuat(ActionEvent event) {
        chuyenManHinh(event, "/View/Login.fxml");
    }

    private void chuyenManHinh(ActionEvent event, String path) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource(path));
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.centerOnScreen();
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Không tìm thấy file: " + path);
        }
    }

    private void thongBao(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
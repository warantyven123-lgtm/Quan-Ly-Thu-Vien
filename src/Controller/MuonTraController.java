package Controller;

import DatabaseConnect.DatabaseConnection;
import Model.Borrow;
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

public class MuonTraController implements Initializable {

    @FXML private TextField txtMaDG;
    @FXML private TextField txtMaSach;
    @FXML private DatePicker dpNgayMuon;
    @FXML private TextField txtTimKiem;
    @FXML private TableColumn<Borrow, java.sql.Date> colNgayHenTra;
    @FXML private TableView<Borrow> tableMuonTra;
    @FXML private TableColumn<Borrow, Integer> colMaPhieu;
    @FXML private TableColumn<Borrow, String> colTenDG;
    @FXML private TableColumn<Borrow, String> colTenSach;
    @FXML private TableColumn<Borrow, Date> colNgayMuon;
    @FXML private Button btnMuon;
    @FXML private Button btnTra;
    @FXML private Button btnGiaHan;
    @FXML private Button btnMenuDocGia;


    private ObservableList<Borrow> listMuonTra;

    @Override
    public void initialize(URL location, ResourceBundle resources) {


        checkRoleAndDisableButtons();

        colMaPhieu.setCellValueFactory(new PropertyValueFactory<>("maPhieu"));
        colTenDG.setCellValueFactory(new PropertyValueFactory<>("tenDocGia"));
        colTenSach.setCellValueFactory(new PropertyValueFactory<>("tenSach"));
        colNgayMuon.setCellValueFactory(new PropertyValueFactory<>("ngayMuon"));
        colNgayHenTra.setCellValueFactory(new PropertyValueFactory<>("ngayHenTra"));
        dpNgayMuon.setValue(LocalDate.now());
        loadTableData();
    }


    private void checkRoleAndDisableButtons() {
        try {

            String role = Model.AccountManager.getCurrentRole();
            System.out.println("Màn hình Mượn Trả - Quyền: " + role);


            if (role != null && (role.equalsIgnoreCase("User") || role.equalsIgnoreCase("DocGia"))) {

                if (btnMuon != null) btnMuon.setDisable(true);
                if (btnTra != null) btnTra.setDisable(true);
                if (btnGiaHan != null) btnGiaHan.setDisable(true);


                if (btnMenuDocGia != null) {
                    btnMenuDocGia.setVisible(false);
                    btnMenuDocGia.setManaged(false);
                }
            }
        } catch (Exception e) {
            System.out.println("Lỗi check quyền Mượn Trả: " + e.getMessage());
        }
    }

    private void loadTableData() {
        listMuonTra = FXCollections.observableArrayList();
        try {
            Connection conn = DatabaseConnection.getConnection();
            String sql = "SELECT mt.*, dg.TenDocGia, s.TenSach " +
                    "FROM MuonTra mt " +
                    "JOIN DocGia dg ON mt.MaDocGia = dg.MaDocGia " +
                    "JOIN Sach s ON mt.MaSach = s.MaSach " +
                    "WHERE mt.TrangThai = N'Đang mượn'";

            ResultSet rs = conn.createStatement().executeQuery(sql);
            while (rs.next()) {
                listMuonTra.add(new Borrow(
                        rs.getInt("MaPhieu"),
                        rs.getInt("MaDocGia"),
                        rs.getString("TenDocGia"),
                        rs.getInt("MaSach"),
                        rs.getString("TenSach"),
                        rs.getDate("NgayMuon"),
                        rs.getDate("NgayHenTra"),
                        rs.getDate("NgayTra"),
                        rs.getString("TrangThai")
                ));
            }
            tableMuonTra.setItems(listMuonTra);
            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    void muonSach(ActionEvent event) {
        try {
            String maDGText = txtMaDG.getText();
            String maSachText = txtMaSach.getText();
            LocalDate ngayMuon = dpNgayMuon.getValue();

            if (maDGText.isEmpty() || maSachText.isEmpty() || ngayMuon == null) {
                thongBao("Lỗi", "Vui lòng nhập đủ thông tin!");
                return;
            }

            int maDG = Integer.parseInt(maDGText);
            int maSach = Integer.parseInt(maSachText);

            Connection conn = DatabaseConnection.getConnection();


            String check = "SELECT * FROM MuonTra WHERE MaSach = ? AND TrangThai = N'Đang mượn'";
            PreparedStatement pstCheck = conn.prepareStatement(check);
            pstCheck.setInt(1, maSach);
            if (pstCheck.executeQuery().next()) {
                thongBao("Lỗi", "Sách này đang được mượn!");
                return;
            }

            String sql = "INSERT INTO MuonTra (MaDocGia, MaSach, NgayMuon, NgayHenTra, TrangThai) VALUES (?, ?, ?, ?, ?)";
            PreparedStatement pst = conn.prepareStatement(sql);
            pst.setInt(1, maDG);
            pst.setInt(2, maSach);
            pst.setDate(3, Date.valueOf(ngayMuon));
            pst.setDate(4, Date.valueOf(ngayMuon.plusDays(7)));
            pst.setString(5, "Đang mượn");

            pst.executeUpdate();
            thongBao("Thành công", "Đã cho mượn sách!");
            loadTableData();
            txtMaDG.clear();
            txtMaSach.clear();
            conn.close();

        } catch (NumberFormatException e) {
            thongBao("Lỗi", "Mã phải là số!");
        } catch (Exception e) {
            e.printStackTrace();
            thongBao("Lỗi", "Lỗi SQL: " + e.getMessage());
        }
    }

    @FXML
    void traSach(ActionEvent event) {
        Borrow selected = tableMuonTra.getSelectionModel().getSelectedItem();
        if (selected == null) {
            thongBao("Cảnh báo", "Chọn dòng cần trả trên bảng!");
            return;
        }
        try {
            Connection conn = DatabaseConnection.getConnection();
            String sql = "UPDATE MuonTra SET NgayTra = ?, TrangThai = ? WHERE MaPhieu = ?";
            PreparedStatement pst = conn.prepareStatement(sql);
            pst.setDate(1, Date.valueOf(LocalDate.now()));
            pst.setString(2, "Đã trả");
            pst.setInt(3, selected.getMaPhieu());

            pst.executeUpdate();
            thongBao("Thành công", "Đã trả sách!");
            loadTableData();
            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    void timKiem(ActionEvent event) {
        String key = txtTimKiem.getText().toLowerCase();
        ObservableList<Borrow> filter = FXCollections.observableArrayList();
        for (Borrow b : listMuonTra) {
            if (b.getTenDocGia().toLowerCase().contains(key) || b.getTenSach().toLowerCase().contains(key)) {
                filter.add(b);
            }
        }
        tableMuonTra.setItems(filter);
    }

    @FXML
    void chonDong() {
        Borrow selected = tableMuonTra.getSelectionModel().getSelectedItem();
        if (selected != null) {
            txtMaDG.setText(String.valueOf(selected.getMaDocGia()));
            txtMaSach.setText(String.valueOf(selected.getMaSach()));
            if(selected.getNgayMuon() != null) dpNgayMuon.setValue(selected.getNgayMuon().toLocalDate());
        }
    }

    @FXML public void hienThiSach(ActionEvent event) { chuyenManHinh(event, "/View/Dashboard.fxml"); }
    @FXML public void hienThiDocGia(ActionEvent event) { chuyenManHinh(event, "/View/QuanLyDocGia.fxml"); }
    @FXML public void dangXuat(ActionEvent event) { chuyenManHinh(event, "/View/Login.fxml"); }

    private void chuyenManHinh(ActionEvent event, String path) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource(path));
            Stage stage = (Stage)((Node)event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.centerOnScreen();
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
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
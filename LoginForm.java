import javafx.application.Application;
import javax.swing.*;
import java.awt.*;

public class LoginForm extends JFrame {
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JCheckBox chkShowPass, chkRemember;
    private JButton btnLogin, btnExit;


    private final String SAMPLE_USER = "admin";
    private final String SAMPLE_PASS = "123456";

    public LoginForm() {
        // 1. Cấu hình cửa sổ chính
        setTitle("Đăng Nhập Hệ Thống");
        setSize(420, 280);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // Căn giữa màn hình
        setResizable(false);         // Khóa kích thước cửa sổ đăng nhập
        setLayout(new BorderLayout(10, 10));

        // 2. Khu vực Tiêu đề (NORTH)
        JLabel lblTitle = new JLabel("ĐĂNG NHẬP TÀI KHOẢN", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 18));
        lblTitle.setForeground(new Color(0, 102, 204));
        lblTitle.setBorder(BorderFactory.createEmptyBorder(15, 0, 5, 0));
        add(lblTitle, BorderLayout.NORTH);

        // 3. Khu vực Nhập liệu (CENTER) sử dụng GridBagLayout để căn chỉnh đẹp
        JPanel pnlForm = new JPanel(new GridBagLayout());
        pnlForm.setBorder(BorderFactory.createEmptyBorder(5, 25, 5, 25));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6); // Khoảng cách giữa các ô
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Hàng 0: Tên đăng nhập
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.3;
        pnlForm.add(new JLabel("Tên đăng nhập:"), gbc);

        gbc.gridx = 1; gbc.gridy = 0; gbc.weightx = 0.7;
        txtUsername = new JTextField(15);
        pnlForm.add(txtUsername, gbc);

        // Hàng 1: Mật khẩu
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.3;
        pnlForm.add(new JLabel("Mật khẩu:"), gbc);

        gbc.gridx = 1; gbc.gridy = 1; gbc.weightx = 0.7;
        txtPassword = new JPasswordField(15);
        pnlForm.add(txtPassword, gbc);

        // Hàng 2: Các tùy chọn Checkbox (Hiện mật khẩu & Ghi nhớ)
        JPanel pnlOptions = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        chkShowPass = new JCheckBox("Hiện mật khẩu");
        chkRemember = new JCheckBox("Ghi nhớ đăng nhập");
        pnlOptions.add(chkShowPass);
        pnlOptions.add(Box.createHorizontalStrut(15)); // Tạo khoảng cách giữa 2 checkbox
        pnlOptions.add(chkRemember);

        gbc.gridx = 1; gbc.gridy = 2;
        pnlForm.add(pnlOptions, gbc);

        add(pnlForm, BorderLayout.CENTER);

        // 4. Khu vực Nút bấm (SOUTH)
        JPanel pnlButtons = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        btnLogin = new JButton("Đăng nhập");
        btnLogin.setBackground(new Color(0, 123, 255));
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setFocusPainted(false);

        btnExit = new JButton("Thoát");
        btnExit.setFocusPainted(false);

        pnlButtons.add(btnLogin);
        pnlButtons.add(btnExit);
        add(pnlButtons, BorderLayout.SOUTH);

        // Gán phím Enter mặc định cho nút Đăng nhập
        getRootPane().setDefaultButton(btnLogin);

        // 5. Xử lý các sự kiện (Events)
        initEvents();
    }

    private void initEvents() {
        // Sự kiện ẩn/hiện mật khẩu
        char defaultEchoChar = txtPassword.getEchoChar();
        chkShowPass.addActionListener(e -> {
            if (chkShowPass.isSelected()) {
                txtPassword.setEchoChar((char) 0); // Hiển thị ký tự thật
            } else {
                txtPassword.setEchoChar(defaultEchoChar); // Ẩn thành dấu chấm/sao
            }
        });

        // Sự kiện nút Đăng nhập
        btnLogin.addActionListener(e -> handleLogin());

        // Sự kiện nút Thoát
        btnExit.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(
                    this,
                    "Bạn có chắc chắn muốn thoát chương trình?",
                    "Xác nhận",
                    JOptionPane.YES_NO_OPTION
            );
            if (confirm == JOptionPane.YES_OPTION) {
                System.exit(0);
            }
        });
    }

    private void handleLogin() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());

        // Kiểm tra dữ liệu rỗng
        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Vui lòng nhập đầy đủ tên đăng nhập và mật khẩu!",
                    "Lỗi nhập liệu",
                    JOptionPane.WARNING_MESSAGE
            );
            if (username.isEmpty()) txtUsername.requestFocus();
            else txtPassword.requestFocus();
            return;
        }

        // Kiểm tra thông tin đăng nhập
        if (username.equals(SAMPLE_USER) && password.equals(SAMPLE_PASS)) {
            String msg = "Đăng nhập thành công! Xin chào " + username + ".";
            if (chkRemember.isSelected()) {
                msg += "\n(Đã lưu trạng thái đăng nhập)";
            }
            JOptionPane.showMessageDialog(this, msg, "Thành công", JOptionPane.INFORMATION_MESSAGE);

            // Đóng form đăng nhập và mở màn hình chính (nếu có)
            this.dispose();
            new Thread(() -> Application.launch(TuitionApp.class)).start();
            // new MainForm().setVisible(true);
        } else {
            JOptionPane.showMessageDialog(
                    this,
                    "Sai tên đăng nhập hoặc mật khẩu!",
                    "Đăng nhập thất bại",
                    JOptionPane.ERROR_MESSAGE
            );
            txtPassword.setText("");
            txtPassword.requestFocus();
        }
    }

    public static void main(String[] args) {
        // Sử dụng giao diện hệ điều hành hiện tại cho đẹp hơn mặc định
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> {
            new LoginForm().setVisible(true);
        });
    }
}
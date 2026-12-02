import javax.swing.*;

// Lớp khởi động: không extends Application, giúp chạy JavaFX trong IntelliJ mà không cần cấu hình module
public class AppLauncher{
    public static void main(String[] args){
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> new LoginForm().setVisible(true));
    }
}
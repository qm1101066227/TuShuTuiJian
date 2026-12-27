package bookrec.ui;

import javax.swing.*;
import java.awt.*;

public class Glyzhujiemian extends JFrame {

    private final String adminName;
    private final Glyui adminPanel = new Glyui();

    public Glyzhujiemian(String adminName) {
        this.adminName = adminName;
        setTitle("图书推荐系统 - 管理员（" + adminName + "）");
        setSize(1000, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JMenuBar menuBar = new JMenuBar();
        menuBar.setBackground(new Color(0x2D6CDF));

        JLabel adminLabel = new JLabel("当前管理员：" + adminName + "   ");
        adminLabel.setForeground(Color.WHITE);
        adminLabel.setFont(new Font("微软雅黑", Font.PLAIN, 13));

        JButton logoutBtn = new JButton("退出登录");
        logoutBtn.setForeground(Color.WHITE);
        logoutBtn.setBackground(new Color(0x2D6CDF));
        logoutBtn.setOpaque(true);
        logoutBtn.setBorderPainted(false);
        logoutBtn.setFocusPainted(false);
        logoutBtn.setFont(new Font("微软雅黑", Font.BOLD, 13));
        logoutBtn.addActionListener(e -> {
            dispose();
            SwingUtilities.invokeLater(() -> new Glydenlu().setVisible(true));
        });

        menuBar.add(Box.createHorizontalGlue());
        menuBar.add(adminLabel);
        menuBar.add(logoutBtn);
        setJMenuBar(menuBar);

        add(adminPanel, BorderLayout.CENTER);
        adminPanel.refresh();
    }
}
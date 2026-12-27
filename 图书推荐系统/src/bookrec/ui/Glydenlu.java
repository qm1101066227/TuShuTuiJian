package bookrec.ui;

import javax.swing.*;

import bookrec.shujufangwen.Gly;

import java.awt.*;

public class Glydenlu extends JFrame {

    private final JTextField usernameField = new JTextField(15);
    private final JPasswordField passwordField = new JPasswordField(15);
    private final Gly adminDao = new Gly();

    public Glydenlu() {
        setTitle("图书推荐系统 - 管理员登录");
        setSize(420, 280);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        JLabel title = new JLabel("管理员登录", SwingConstants.CENTER);
        title.setFont(new Font("微软雅黑", Font.BOLD, 22));
        title.setBorder(BorderFactory.createEmptyBorder(20, 0, 10, 0));

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0; gbc.gridy = 0; form.add(new JLabel("管理员账号："), gbc);
        gbc.gridx = 1;               form.add(usernameField, gbc);
        gbc.gridx = 0; gbc.gridy = 1; form.add(new JLabel("密    码："), gbc);
        gbc.gridx = 1;               form.add(passwordField, gbc);

        JButton loginBtn = new JButton("登录");
        JButton cancelBtn = new JButton("返回");
        JPanel btns = new JPanel();
        btns.add(loginBtn);
        btns.add(cancelBtn);

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        form.add(btns, gbc);

        add(title, BorderLayout.NORTH);
        add(form, BorderLayout.CENTER);

        loginBtn.addActionListener(e -> doLogin());
        cancelBtn.addActionListener(e -> dispose());
        getRootPane().setDefaultButton(loginBtn);
    }

    private void doLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请输入管理员账号和密码");
            return;
        }
        if (!adminDao.login(username, password)) {
            JOptionPane.showMessageDialog(this, "管理员账号或密码错误");
            return;
        }
        dispose();
        SwingUtilities.invokeLater(() -> new Glyzhujiemian(username).setVisible(true));
    }
}
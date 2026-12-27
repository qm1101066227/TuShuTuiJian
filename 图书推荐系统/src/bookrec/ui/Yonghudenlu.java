package bookrec.ui;

import bookrec.shitilei.User;
import bookrec.shujufangwen.*;

import javax.swing.*;
import java.awt.*;

public class Yonghudenlu extends JFrame {

    private final JTextField usernameField = new JTextField(15);
    private final JPasswordField passwordField = new JPasswordField(15);
    private final UserDao userDao = new UserDao();

    public Yonghudenlu() {
        setTitle("图书推荐系统 - 登录");
        setSize(420, 280);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        JLabel title = new JLabel("图书推荐系统", SwingConstants.CENTER);
        title.setFont(new Font("微软雅黑", Font.BOLD, 22));
        title.setBorder(BorderFactory.createEmptyBorder(20, 0, 10, 0));

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0; gbc.gridy = 0; form.add(new JLabel("用户名："), gbc);
        gbc.gridx = 1;               form.add(usernameField, gbc);
        gbc.gridx = 0; gbc.gridy = 1; form.add(new JLabel("密  码："), gbc);
        gbc.gridx = 1;               form.add(passwordField, gbc);

        JButton loginBtn = new JButton("登录");
        JButton registerBtn = new JButton("注册");
        JButton adminBtn = new JButton("管理员登录");
        JPanel btns = new JPanel();
        btns.add(loginBtn);
        btns.add(registerBtn);
        btns.add(adminBtn);

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        form.add(btns, gbc);

        add(title, BorderLayout.NORTH);
        add(form, BorderLayout.CENTER);

        loginBtn.addActionListener(e -> doLogin());
        registerBtn.addActionListener(e -> doRegister());
        getRootPane().setDefaultButton(loginBtn);
        adminBtn.addActionListener(e -> {
            dispose();
            SwingUtilities.invokeLater(() -> new Glydenlu().setVisible(true));
        });
    }

    private void doLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请输入用户名和密码");
            return;
        }
        User user = userDao.login(username, password);
        if (user == null) {
            JOptionPane.showMessageDialog(this, "用户名或密码错误");
            return;
        }
        dispose();
        SwingUtilities.invokeLater(() -> new Yonghuzhujiemian(user).setVisible(true));
    }

    private void doRegister() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请输入用户名和密码");
            return;
        }
        if (userDao.exists(username)) {
            JOptionPane.showMessageDialog(this, "用户名已存在");
            return;
        }
        String nickname = JOptionPane.showInputDialog(this, "请输入昵称", username);
        if (nickname == null || nickname.trim().isEmpty()) nickname = username;

        User u = userDao.register(username, password, nickname.trim());
        if (u == null) {
            JOptionPane.showMessageDialog(this, "注册失败，请检查数据库连接");
            return;
        }
        JOptionPane.showMessageDialog(this, "注册成功，请登录");
    }
}
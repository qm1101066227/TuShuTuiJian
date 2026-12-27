package bookrec.ui;

import javax.swing.*;

import bookrec.shitilei.User;

import java.awt.*;

public class Yonghuzhujiemian extends JFrame {

    private final User user;
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel content = new JPanel(cardLayout);

    private Shouye allBooksPanel;
    private Tuijian homePanel;
    private Shoucangui favoritePanel;
    private Lishijilu historyPanel;
    private My profilePanel;

    private final JButton[] menuButtons = new JButton[5];

    public Yonghuzhujiemian(User user) {
        this.user = user;
        setTitle("图书推荐系统 - " + user.getNickname());
        setSize(1000, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        initMenuBar();
        initContent();
    }

    private void initMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        menuBar.setBackground(new Color(0x2D6CDF));

        String[] names = {"首页", "推荐", "收藏", "历史记录", "我的"};
        for (int i = 0; i < names.length; i++) {
            JButton btn = new JButton(names[i]);
            btn.setForeground(Color.WHITE);
            btn.setBackground(new Color(0x2D6CDF));
            btn.setOpaque(true);
            btn.setBorderPainted(false);
            btn.setFocusPainted(false);
            btn.setFont(new Font("微软雅黑", Font.BOLD, 14));
            btn.setPreferredSize(new Dimension(110, 36));
            btn.setMargin(new Insets(0, 0, 0, 0));
            final int idx = i;
            btn.addActionListener(e -> switchTo(idx));
            menuButtons[i] = btn;
            menuBar.add(btn);
            menuBar.add(Box.createHorizontalStrut(4));
        }
        menuBar.add(Box.createHorizontalGlue());

        JLabel userLabel = new JLabel("当前用户：" + user.getNickname() + "   ");
        userLabel.setForeground(Color.WHITE);
        userLabel.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        menuBar.add(userLabel);

        setJMenuBar(menuBar);
    }

    private void initContent() {
        allBooksPanel = new Shouye(user);
        homePanel     = new Tuijian(user);
        favoritePanel = new Shoucangui(user);
        historyPanel  = new Lishijilu(user);
        profilePanel  = new My(user);

        content.add(allBooksPanel, "0");
        content.add(homePanel,     "1");
        content.add(favoritePanel, "2");
        content.add(historyPanel,  "3");
        content.add(profilePanel,  "4");

        add(content, BorderLayout.CENTER);
        switchTo(0);
    }

    private void switchTo(int index) {
        cardLayout.show(content, String.valueOf(index));
        for (int i = 0; i < menuButtons.length; i++) {
            menuButtons[i].setBackground(i == index
                    ? new Color(0x1B4FA8)
                    : new Color(0x2D6CDF));
        }
        switch (index) {
            case 0: allBooksPanel.refresh();  break;
            case 1: homePanel.refresh();      break;
            case 2: favoritePanel.refresh();  break;
            case 3: historyPanel.refresh();   break;
            case 4: profilePanel.refresh();   break;
        }
    }
}
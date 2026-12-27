package bookrec.ui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import bookrec.hexin.RecommendService;
import bookrec.shitilei.User;
import bookrec.shujufangwen.Jieyuejilu;
import bookrec.shujufangwen.Shoucang;

import java.awt.*;
import java.util.Map;

public class My extends JPanel {

    private final User user;
    private final Jieyuejilu borrowDao = new Jieyuejilu();
    private final Shoucang favoriteDao = new Shoucang();
    private final RecommendService recommendService = new RecommendService();

    private final JLabel nameLabel = new JLabel();
    private final JLabel nicknameLabel = new JLabel();
    private final JLabel createdLabel = new JLabel();
    private final JLabel borrowCountLabel = new JLabel();
    private final JLabel favCountLabel = new JLabel();

    private final DefaultTableModel prefModel =
            new DefaultTableModel(new String[]{"偏好分类", "匹配度（权重占比）"}, 0) {
                @Override public boolean isCellEditable(int r, int c) { return false; }
            };

    public My(User user) {
        this.user = user;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        Font f = new Font("微软雅黑", Font.PLAIN, 14);
        nameLabel.setFont(f);
        nicknameLabel.setFont(f);
        createdLabel.setFont(f);
        borrowCountLabel.setFont(f);
        favCountLabel.setFont(f);

        JPanel info = new JPanel(new GridLayout(5, 1, 4, 4));
        info.add(nameLabel);
        info.add(nicknameLabel);
        info.add(createdLabel);
        info.add(borrowCountLabel);
        info.add(favCountLabel);

        JTable table = new JTable(prefModel);
        table.setRowHeight(28);
        table.getTableHeader().setReorderingAllowed(false);

        JPanel prefPanel = new JPanel(new BorderLayout(4, 4));
        JLabel prefTitle = new JLabel("偏好分类分布（借阅 1 分/本，收藏 2 分/本）");
        prefTitle.setFont(new Font("微软雅黑", Font.BOLD, 14));
        prefPanel.add(prefTitle, BorderLayout.NORTH);
        prefPanel.add(new JScrollPane(table), BorderLayout.CENTER);

        add(info, BorderLayout.NORTH);
        add(prefPanel, BorderLayout.CENTER);
    }

    public void refresh() {
        nameLabel.setText("用户名：" + user.getUsername());
        nicknameLabel.setText("昵称：" + user.getNickname());
        createdLabel.setText("注册时间：" + user.getCreatedAt());
        borrowCountLabel.setText("累计借阅：" + borrowDao.countByUser(user.getUserId()) + " 次");
        favCountLabel.setText("收藏图书：" + favoriteDao.countByUser(user.getUserId()) + " 本");

        prefModel.setRowCount(0);
        Map<String, Double> pref = recommendService.typePreference(user.getUserId());
        for (Map.Entry<String, Double> e : pref.entrySet()) {
            prefModel.addRow(new Object[]{e.getKey(), String.format("%.1f%%", e.getValue() * 100)});
        }
    }
}
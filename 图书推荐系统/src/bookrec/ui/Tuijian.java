package bookrec.ui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import bookrec.hexin.RecommendService;
import bookrec.shitilei.Book;
import bookrec.shitilei.User;
import bookrec.shujufangwen.Jieyuejilu;
import bookrec.shujufangwen.Shoucang;

import java.awt.*;
import java.util.List;
import java.util.Map;

public class Tuijian extends JPanel {

    private final User user;
    private final RecommendService recommendService = new RecommendService();
    private final Jieyuejilu borrowDao = new Jieyuejilu();
    private final Shoucang favoriteDao = new Shoucang();

    private final DefaultTableModel model;
    private final JTable table;
    private final JLabel summaryLabel = new JLabel(" ");
    private final JLabel msgLabel = new JLabel(" ");
    private List<RecommendService.RecItem> currentItems;

    public Tuijian(User user) {
        this.user = user;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        msgLabel.setForeground(new Color(0x666666));
        JPanel top = new JPanel(new GridLayout(2, 1, 0, 4));
        top.add(summaryLabel);
        top.add(msgLabel);

        // 书名前增加书号
        model = new DefaultTableModel(
                new String[]{"书号", "书名", "作者", "分类", "简介"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        table.setRowHeight(28);
        table.getTableHeader().setReorderingAllowed(false);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        JButton borrowBtn = new JButton("借阅选中");
        JButton favBtn = new JButton("加入收藏");
        JButton refreshBtn = new JButton("刷新推荐");
        bottom.add(borrowBtn);
        bottom.add(favBtn);
        bottom.add(refreshBtn);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        borrowBtn.addActionListener(e -> doBorrow());
        favBtn.addActionListener(e -> doFavorite());
        refreshBtn.addActionListener(e -> refresh());

        refresh();
    }

    public void refresh() {
        RecommendService.RecResult res = recommendService.recommend(user.getUserId(), 5);
        currentItems = res.getItems();

        model.setRowCount(0);
        for (RecommendService.RecItem item : currentItems) {
            Book b = item.getBook();
            model.addRow(new Object[]{
                    b.getBookId(),
                    b.getBookName(),
                    b.getAuthor(),
                    b.getBookType(),
                    b.getIntroduction()
            });
        }

        StringBuilder sb = new StringBuilder("<html><b>您的偏好分类：</b>");
        Map<String, Double> pref = res.getTypeMatch();
        if (pref.isEmpty()) {
            sb.append("暂无");
        } else {
            for (Map.Entry<String, Double> e : pref.entrySet()) {
                sb.append(String.format("<span style='color:#2D6CDF'>%s %.0f%%</span>&nbsp;&nbsp;",
                        e.getKey(), e.getValue() * 100));
            }
        }
        sb.append("</html>");
        summaryLabel.setText(sb.toString());
        msgLabel.setText(res.getMessage());
    }

    private void doBorrow() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "请先选择一本图书");
            return;
        }
        Book b = currentItems.get(row).getBook();
        borrowDao.add(user.getUserId(), b.getBookId());
        JOptionPane.showMessageDialog(this, "已借阅《" + b.getBookName() + "》");
        refresh();
    }

    private void doFavorite() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "请先选择一本图书");
            return;
        }
        Book b = currentItems.get(row).getBook();
        if (favoriteDao.exists(user.getUserId(), b.getBookId())) {
            JOptionPane.showMessageDialog(this, "该图书已在收藏中");
            return;
        }
        favoriteDao.add(user.getUserId(), b.getBookId());
        JOptionPane.showMessageDialog(this, "已收藏《" + b.getBookName() + "》");
        refresh();
    }
}
package bookrec.ui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import bookrec.shitilei.Book;
import bookrec.shitilei.User;
import bookrec.shujufangwen.BookDao;
import bookrec.shujufangwen.Shoucang;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class Shoucangui extends JPanel {

    private final User user;
    private final Shoucang favoriteDao = new Shoucang();
    private final BookDao bookDao = new BookDao();

    private final DefaultTableModel model;
    private final JTable table;
    private List<Book> currentBooks = new ArrayList<>();

    public Shoucangui(User user) {
        this.user = user;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JLabel tip = new JLabel("手动标记喜好：收藏参与首页推荐（历史记录每次借阅 1 分，收藏 2 分/本，均计入偏好权重）");
        tip.setForeground(new Color(0x666666));

        // 书名前增加书号
        model = new DefaultTableModel(
                new String[]{"书号", "书名", "作者", "分类", "简介"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        table.setRowHeight(28);
        table.getTableHeader().setReorderingAllowed(false);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        JButton addBtn = new JButton("添加喜好图书");
        JButton removeBtn = new JButton("取消收藏");
        JButton refreshBtn = new JButton("刷新");
        bottom.add(addBtn);
        bottom.add(removeBtn);
        bottom.add(refreshBtn);

        add(tip, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        addBtn.addActionListener(e -> addFavorite());
        removeBtn.addActionListener(e -> removeFavorite());
        refreshBtn.addActionListener(e -> refresh());
    }

    public void refresh() {
        currentBooks = favoriteDao.findBooksByUser(user.getUserId());
        model.setRowCount(0);
        for (Book b : currentBooks) {
            model.addRow(new Object[]{
                    b.getBookId(),
                    b.getBookName(),
                    b.getAuthor(),
                    b.getBookType(),
                    b.getIntroduction()
            });
        }
    }

    private void addFavorite() {
        List<Book> all = bookDao.findAll();
        List<Book> candidates = new ArrayList<>();
        for (Book b : all) {
            if (!favoriteDao.exists(user.getUserId(), b.getBookId())) candidates.add(b);
        }
        if (candidates.isEmpty()) {
            JOptionPane.showMessageDialog(this, "所有图书都已在收藏中");
            return;
        }
        Tanchuang dlg = new Tanchuang(
                SwingUtilities.getWindowAncestor(this), "选择喜欢的图书", candidates, true);
        dlg.setVisible(true);

        List<Book> picked = dlg.getSelectedBooks();
        if (picked.isEmpty()) return;
        for (Book b : picked) favoriteDao.add(user.getUserId(), b.getBookId());
        JOptionPane.showMessageDialog(this, "已添加 " + picked.size() + " 本喜好图书");
        refresh();
    }

    private void removeFavorite() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "请先选择一本图书");
            return;
        }
        Book b = currentBooks.get(row);
        if (JOptionPane.showConfirmDialog(this, "确定取消收藏《" + b.getBookName() + "》？",
                "确认", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }
        favoriteDao.remove(user.getUserId(), b.getBookId());
        refresh();
    }
}
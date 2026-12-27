package bookrec.ui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import bookrec.shitilei.Book;
import bookrec.shitilei.Jieyue;
import bookrec.shitilei.User;
import bookrec.shujufangwen.BookDao;
import bookrec.shujufangwen.Jieyuejilu;

import java.awt.*;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Lishijilu extends JPanel {

    private final User user;
    private final Jieyuejilu borrowDao = new Jieyuejilu();
    private final BookDao bookDao = new BookDao();

    private final DefaultTableModel model;

    public Lishijilu(User user) {
        this.user = user;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JLabel tip = new JLabel("我的借阅记录（按借阅时间倒序）");
        tip.setForeground(new Color(0x666666));

        // 书名前增加书号
        model = new DefaultTableModel(
                new String[]{"书号", "书名", "作者", "分类", "借阅日期", "归还日期"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(model);
        table.setRowHeight(28);
        table.getTableHeader().setReorderingAllowed(false);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        JButton addBtn = new JButton("借阅新书");
        JButton refreshBtn = new JButton("刷新");
        bottom.add(addBtn);
        bottom.add(refreshBtn);

        add(tip, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        addBtn.addActionListener(e -> borrowNew());
        refreshBtn.addActionListener(e -> refresh());
    }

    public void refresh() {
        List<Jieyue> records = borrowDao.findRecordsByUser(user.getUserId());
        model.setRowCount(0);
        for (Jieyue r : records) {
            model.addRow(new Object[]{
                    r.getBookId(),
                    r.getBookName(),
                    r.getAuthor(),
                    r.getBookType(),
                    r.getBorrowDate(),
                    r.getReturnDate() == null ? "未归还" : r.getReturnDate()
            });
        }
    }

    private void borrowNew() {
        List<Book> all = bookDao.findAll();
        Set<Integer> borrowedIds = new HashSet<>();
        for (Book b : borrowDao.findBooksByUser(user.getUserId())) {
            borrowedIds.add(b.getBookId());
        }

        List<Book> candidates = new ArrayList<>();
        for (Book b : all) {
            if (!borrowedIds.contains(b.getBookId())) candidates.add(b);
        }
        if (candidates.isEmpty()) {
            JOptionPane.showMessageDialog(this, "所有图书都已借阅过");
            return;
        }
        Tanchuang dlg = new Tanchuang(
                SwingUtilities.getWindowAncestor(this), "选择要借阅的图书", candidates, true);
        dlg.setVisible(true);

        List<Book> picked = dlg.getSelectedBooks();
        if (picked.isEmpty()) return;
        for (Book b : picked) borrowDao.add(user.getUserId(), b.getBookId());
        JOptionPane.showMessageDialog(this, "已借阅 " + picked.size() + " 本图书");
        refresh();
    }
}
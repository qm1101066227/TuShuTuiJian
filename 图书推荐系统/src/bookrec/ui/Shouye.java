package bookrec.ui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import bookrec.shitilei.Book;
import bookrec.shitilei.User;
import bookrec.shujufangwen.BookDao;
import bookrec.shujufangwen.Jieyuejilu;
import bookrec.shujufangwen.Shoucang;

import java.awt.*;
import java.util.List;

/**
 * 首页：排列全部图书（支持按书号ISBN / 书名 / 作者 搜索）
 */
public class Shouye extends JPanel {

    private static final String[] TYPE_VALUES = {"ISBN", "bookName", "AUTHOR"};

    private final User user;
    private final BookDao bookDao = new BookDao();
    private final Jieyuejilu borrowDao = new Jieyuejilu();
    private final Shoucang favoriteDao = new Shoucang();

    private final DefaultTableModel model;
    private final JTable table;
    private List<Book> currentBooks;

    private final JComboBox<String> typeBox;
    private final JTextField keywordField = new JTextField(15);
    private final JCheckBox exactCheck = new JCheckBox("完整查询");

    public Shouye(User user) {
        this.user = user;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel top = new JPanel(new BorderLayout(0, 6));
        JLabel tip = new JLabel("首页：全部图书");
        tip.setFont(new Font("微软雅黑", Font.BOLD, 15));
        tip.setForeground(new Color(0x333333));
        top.add(tip, BorderLayout.NORTH);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        searchPanel.add(new JLabel("查询类型:"));
        typeBox = new JComboBox<>(new String[]{"书号ISBN", "书名", "作者"});
        searchPanel.add(typeBox);

        searchPanel.add(new JLabel("关键词:"));
        searchPanel.add(keywordField);
        searchPanel.add(exactCheck);

        JButton searchBtn = new JButton("查询");
        JButton resetBtn = new JButton("显示全部");
        searchPanel.add(searchBtn);
        searchPanel.add(resetBtn);
        top.add(searchPanel, BorderLayout.CENTER);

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
        JButton refreshBtn = new JButton("刷新");
        bottom.add(borrowBtn);
        bottom.add(favBtn);
        bottom.add(refreshBtn);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        searchBtn.addActionListener(e -> doSearch());
        resetBtn.addActionListener(e -> {
            keywordField.setText("");
            exactCheck.setSelected(false);
            refresh();
        });
        borrowBtn.addActionListener(e -> doBorrow());
        favBtn.addActionListener(e -> doFavorite());
        refreshBtn.addActionListener(e -> refresh());
    }

    public void refresh() {
        currentBooks = bookDao.findAll();
        fillTable();
    }

    private void doSearch() {
        String searchType = TYPE_VALUES[typeBox.getSelectedIndex()];
        String keyword = keywordField.getText().trim();
        boolean exact = exactCheck.isSelected();

        if (keyword.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请输入查询关键词");
            return;
        }
        currentBooks = bookDao.search(searchType, keyword, exact);
        if (currentBooks.isEmpty()) {
            model.setRowCount(0);
            JOptionPane.showMessageDialog(this, "未查询到匹配的图书");
            return;
        }
        fillTable();
    }

    private void fillTable() {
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

    private void doBorrow() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "请先选择一本图书");
            return;
        }
        Book b = currentBooks.get(row);
        borrowDao.add(user.getUserId(), b.getBookId());
        JOptionPane.showMessageDialog(this, "已借阅《" + b.getBookName() + "》");
    }

    private void doFavorite() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "请先选择一本图书");
            return;
        }
        Book b = currentBooks.get(row);
        if (favoriteDao.exists(user.getUserId(), b.getBookId())) {
            JOptionPane.showMessageDialog(this, "该图书已在收藏中");
            return;
        }
        favoriteDao.add(user.getUserId(), b.getBookId());
        JOptionPane.showMessageDialog(this, "已收藏《" + b.getBookName() + "》");
    }
}
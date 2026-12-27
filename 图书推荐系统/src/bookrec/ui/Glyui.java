package bookrec.ui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import bookrec.shitilei.Book;
import bookrec.shujufangwen.BookDao;

import java.awt.*;
import java.util.List;

/**
 * 管理员功能面板：图书管理（增删改查 + 搜索）
 * 保留原类名 zengshangai，作为管理员主界面内容区
 */
public class Glyui extends JPanel {

    private static final String[] TYPE_VALUES = {"ISBN", "bookName", "AUTHOR"};

    private final BookDao bookDao = new BookDao();
    private final DefaultTableModel model;
    private final JTable table;
    private List<Book> currentBooks;

    private final JComboBox<String> typeBox;
    private final JTextField keywordField = new JTextField(15);
    private final JCheckBox exactCheck = new JCheckBox("完整查询");

    public Glyui() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        // 顶部：标题 + 搜索栏
        JPanel top = new JPanel(new BorderLayout(0, 6));
        JLabel tip = new JLabel("图书管理：可对图书进行新增、修改、删除、搜索操作");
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

        // 表头：编号 -> 书号
        model = new DefaultTableModel(
                new String[]{"书号", "书名", "作者", "分类", "简介"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        table.setRowHeight(28);
        table.getTableHeader().setReorderingAllowed(false);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        JButton addBtn = new JButton("新增图书");
        JButton editBtn = new JButton("修改选中");
        JButton delBtn = new JButton("删除选中");
        JButton refreshBtn = new JButton("刷新");
        bottom.add(addBtn);
        bottom.add(editBtn);
        bottom.add(delBtn);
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
        addBtn.addActionListener(e -> addBook());
        editBtn.addActionListener(e -> editBook());
        delBtn.addActionListener(e -> deleteBook());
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

    private void addBook() {
        Book b = showBookDialog(null, "新增图书");
        if (b == null) return;

        if (bookDao.findById(b.getBookId()) != null) {
            JOptionPane.showMessageDialog(this, "书号 " + b.getBookId() + " 已存在，请使用其他书号");
            return;
        }

        if (bookDao.add(b)) {
            JOptionPane.showMessageDialog(this, "新增成功");
            refresh();
        } else {
            JOptionPane.showMessageDialog(this, "新增失败，请检查数据库连接");
        }
    }

    private void editBook() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "请先选择一本图书");
            return;
        }
        Book old = currentBooks.get(row);
        Book b = showBookDialog(old, "修改图书");
        if (b == null) return;
        b.setBookId(old.getBookId());
        if (bookDao.update(b)) {
            JOptionPane.showMessageDialog(this, "修改成功");
            refresh();
        } else {
            JOptionPane.showMessageDialog(this, "修改失败，请检查数据库连接");
        }
    }

    private void deleteBook() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "请先选择一本图书");
            return;
        }
        Book b = currentBooks.get(row);
        int confirm = JOptionPane.showConfirmDialog(this,
                "确定删除《" + b.getBookName() + "》（书号 " + b.getBookId() + "）？",
                "确认删除", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        if (bookDao.delete(b.getBookId())) {
            JOptionPane.showMessageDialog(this, "删除成功");
            refresh();
        } else {
            JOptionPane.showMessageDialog(this, "删除失败（该图书可能已被借阅或收藏）");
        }
    }

    /**
     * 图书表单对话框；book 为 null 表示新增
     * 新增时需填写书号，修改时书号只读
     */
    private Book showBookDialog(Book book, String title) {
        boolean isEdit = (book != null);

        JTextField idField = new JTextField(isEdit ? String.valueOf(book.getBookId()) : "", 20);
        idField.setEditable(!isEdit);   // 修改时书号不可改
        JTextField nameField = new JTextField(isEdit ? book.getBookName() : "", 20);
        JTextField authorField = new JTextField(isEdit ? book.getAuthor() : "", 20);
        JTextField typeField = new JTextField(isEdit ? book.getBookType() : "", 20);
        JTextArea introArea = new JTextArea(isEdit ? book.getIntroduction() : "", 4, 20);
        introArea.setLineWrap(true);
        introArea.setWrapStyleWord(true);

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0; form.add(new JLabel("书号："), gbc);
        gbc.gridx = 1;               form.add(idField, gbc);
        gbc.gridx = 0; gbc.gridy = 1; form.add(new JLabel("书名："), gbc);
        gbc.gridx = 1;               form.add(nameField, gbc);
        gbc.gridx = 0; gbc.gridy = 2; form.add(new JLabel("作者："), gbc);
        gbc.gridx = 1;               form.add(authorField, gbc);
        gbc.gridx = 0; gbc.gridy = 3; form.add(new JLabel("分类："), gbc);
        gbc.gridx = 1;               form.add(typeField, gbc);
        gbc.gridx = 0; gbc.gridy = 4; form.add(new JLabel("简介："), gbc);
        gbc.gridx = 1;               form.add(new JScrollPane(introArea), gbc);

        int result = JOptionPane.showConfirmDialog(this, form, title,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) return null;

        // 校验书号
        int bookId;
        if (isEdit) {
            bookId = book.getBookId();
        } else {
            String idText = idField.getText().trim();
            if (idText.isEmpty()) {
                JOptionPane.showMessageDialog(this, "请输入书号");
                return null;
            }
            try {
                bookId = Integer.parseInt(idText);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "书号必须是正整数");
                return null;
            }
            if (bookId <= 0) {
                JOptionPane.showMessageDialog(this, "书号必须是正整数");
                return null;
            }
        }

        String name = nameField.getText().trim();
        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "书名不能为空");
            return null;
        }

        Book b = new Book();
        b.setBookId(bookId);
        b.setBookName(name);
        b.setAuthor(authorField.getText().trim());
        b.setBookType(typeField.getText().trim());
        b.setIntroduction(introArea.getText().trim());
        return b;
    }
}
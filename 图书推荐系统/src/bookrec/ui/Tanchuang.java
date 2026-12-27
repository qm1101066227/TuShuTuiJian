package bookrec.ui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import bookrec.shitilei.Book;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class Tanchuang extends JDialog {

    private final DefaultTableModel model;
    private final JTable table;
    private final List<Book> books;
    private final List<Book> selected = new ArrayList<>();

    public Tanchuang(Window owner, String title, List<Book> books, boolean multiSelect) {
        super(owner, title, ModalityType.APPLICATION_MODAL);
        this.books = books;

        setSize(680, 460);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout(8, 8));

        model = new DefaultTableModel(
                new String[]{"书名", "作者", "分类", "简介"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        table.setRowHeight(26);
        table.setSelectionMode(multiSelect
                ? ListSelectionModel.MULTIPLE_INTERVAL_SELECTION
                : ListSelectionModel.SINGLE_SELECTION);

        for (Book b : books) {
            model.addRow(new Object[]{
                    b.getBookName(),
                    b.getAuthor(),
                    b.getBookType(),
                    b.getIntroduction()
            });
        }

        JButton ok = new JButton("确定");
        JButton cancel = new JButton("取消");
        ok.addActionListener(e -> {
            selected.clear();
            for (int row : table.getSelectedRows()) selected.add(books.get(row));
            dispose();
        });
        cancel.addActionListener(e -> dispose());

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        bottom.add(ok);
        bottom.add(cancel);

        add(new JScrollPane(table), BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);
    }

    public List<Book> getSelectedBooks() {
        return selected;
    }
}
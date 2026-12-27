package bookrec.hexin;

import java.util.*;

import bookrec.shitilei.Book;
import bookrec.shitilei.Jieyue;
import bookrec.shujufangwen.BookDao;
import bookrec.shujufangwen.Jieyuejilu;
import bookrec.shujufangwen.Shoucang;

public class RecommendService {

    public static final double MIN_MATCH = 0.6;

    private final BookDao bookDao = new BookDao();
    private final Jieyuejilu borrowDao = new Jieyuejilu();
    private final Shoucang favoriteDao = new Shoucang();

    public static class RecItem {
        private final Book book;
        private final double match;
        private final boolean strict;

        public RecItem(Book book, double match, boolean strict) {
            this.book = book;
            this.match = match;
            this.strict = strict;
        }

        public Book getBook() { return book; }
        public double getMatch() { return match; }
        public boolean isStrict() { return strict; }
    }

    public static class RecResult {
        private List<RecItem> items = new ArrayList<>();
        private Map<String, Double> typeMatch = new LinkedHashMap<>();
        private String message = "";
        private boolean random = false;

        public List<RecItem> getItems() { return items; }
        public void setItems(List<RecItem> items) { this.items = items; }

        public Map<String, Double> getTypeMatch() { return typeMatch; }
        public void setTypeMatch(Map<String, Double> typeMatch) { this.typeMatch = typeMatch; }

        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }

        public boolean isRandom() { return random; }
        public void setRandom(boolean random) { this.random = random; }
    }

    /**
     * 统计用户偏好：
     * 历史记录（借阅记录）每条 1 分（按借阅次数累计，不去重）
     * 收藏记录每本 2 分
     * 归一化为占比
     */
    public Map<String, Double> typePreference(int userId) {
        Map<String, Double> weight = new HashMap<>();

        // 历史记录（借阅记录）：每条 1 分，同一本书借阅多次按多次累计
        for (Jieyue r : borrowDao.findRecordsByUser(userId)) {
            if (r.getBookType() != null && !r.getBookType().isEmpty()) {
                weight.merge(r.getBookType(), 1.0, Double::sum);
            }
        }
        // 收藏记录：2 分/本
        for (Book b : favoriteDao.findBooksByUser(userId)) {
            weight.merge(b.getBookType(), 2.0, Double::sum);
        }

        double total = weight.values().stream().mapToDouble(Double::doubleValue).sum();
        Map<String, Double> result = new LinkedHashMap<>();
        if (total <= 0) return result;

        weight.entrySet().stream()
                .sorted((a, b) -> Double.compare(b.getValue(), a.getValue()))
                .forEach(e -> result.put(e.getKey(), e.getValue() / total));
        return result;
    }

    public RecResult recommend(int userId, int topN) {
        RecResult result = new RecResult();

        Map<String, Double> matchMap = typePreference(userId);
        result.setTypeMatch(matchMap);

        // 排除已借阅/已收藏图书（去重，不重复推荐）
        Set<Integer> excluded = new HashSet<>();
        for (Book b : borrowDao.findBooksByUser(userId)) excluded.add(b.getBookId());
        for (Book b : favoriteDao.findBooksByUser(userId)) excluded.add(b.getBookId());

        // 既没有历史记录也没有收藏 -> 随机推荐
        if (matchMap.isEmpty()) {
            return randomRecommend(result, excluded, topN);
        }

        // 严格模式：单个分类匹配度 >= 60%
        Set<String> hitTypes = new LinkedHashSet<>();
        for (Map.Entry<String, Double> e : matchMap.entrySet()) {
            if (e.getValue() >= MIN_MATCH) hitTypes.add(e.getKey());
        }
        boolean strict = !hitTypes.isEmpty();

        // 如果单一分类都不足 60%，按占比从高到低累加到 >= 60%
        if (!strict) {
            double acc = 0;
            for (Map.Entry<String, Double> e : matchMap.entrySet()) {
                hitTypes.add(e.getKey());
                acc += e.getValue();
                if (acc >= MIN_MATCH) break;
            }
        }

        List<Book> candidates = bookDao.findByBookTypes(hitTypes);
        candidates.sort((a, b) -> {
            int c = Double.compare(matchMap.get(b.getBookType()), matchMap.get(a.getBookType()));
            return c != 0 ? c : a.getBookName().compareTo(b.getBookName());
        });

        List<RecItem> items = new ArrayList<>();
        for (Book b : candidates) {
            if (excluded.contains(b.getBookId())) continue;
            items.add(new RecItem(b, matchMap.get(b.getBookType()), strict));
            if (items.size() >= topN) break;
        }

        // 匹配分类下没有可推荐图书 -> 随机推荐
        if (items.isEmpty()) {
            return randomRecommend(result, excluded, topN);
        }

        result.setItems(items);
        if (strict) {
            result.setMessage("推荐结果基于与您历史借阅/收藏偏好匹配度 ≥ 60% 的分类。");
        } else {
            result.setMessage("您的偏好较分散，单分类不足 60%，已按累计匹配度 ≥ 60% 的分类推荐。");
        }

        return result;
    }

    /**
     * 随机推荐：排除已借阅/已收藏图书后，随机打乱取前 topN 本
     */
    private RecResult randomRecommend(RecResult result, Set<Integer> excluded, int topN) {
        result.setRandom(true);

        List<Book> pool = new ArrayList<>();
        for (Book b : bookDao.findAll()) {
            if (!excluded.contains(b.getBookId())) pool.add(b);
        }

        if (pool.isEmpty()) {
            result.setItems(new ArrayList<>());
            result.setMessage("暂无可推荐的图书（可能已全部借阅或收藏）。");
            return result;
        }

        Collections.shuffle(pool);

        List<RecItem> items = new ArrayList<>();
        for (Book b : pool) {
            items.add(new RecItem(b, 0.0, false));
            if (items.size() >= topN) break;
        }
        result.setItems(items);
        result.setMessage("暂无有效的偏好数据（或匹配分类下已无新书），已为您随机推荐图书。");
        return result;
    }
}
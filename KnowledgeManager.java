import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Collectors;

public class KnowledgeManager {
    private final Path dataFile;
    private final List<KnowledgeItem> items;

    public KnowledgeManager(String dataFilePath) throws IOException {
        this.dataFile = Paths.get(dataFilePath);
        this.items = new ArrayList<>();
        load();
    }

    public KnowledgeItem add(String title, String content, List<String> tags) throws IOException {
        KnowledgeItem item = new KnowledgeItem(title, content, tags);
        items.add(item);
        save();
        return item;
    }

    public Optional<KnowledgeItem> findById(String id) {
        return items.stream().filter(i -> i.getId().equals(id)).findFirst();
    }

    public List<KnowledgeItem> findAll() {
        return Collections.unmodifiableList(items);
    }

    public List<KnowledgeItem> search(String query) {
        return items.stream()
            .filter(i -> i.matchesQuery(query))
            .collect(Collectors.toList());
    }

    public List<KnowledgeItem> findByTag(String tag) {
        String lower = tag.toLowerCase();
        return items.stream()
            .filter(i -> i.getTags().stream().anyMatch(t -> t.toLowerCase().equals(lower)))
            .collect(Collectors.toList());
    }

    public boolean update(String id, String newTitle, String newContent, List<String> newTags) throws IOException {
        Optional<KnowledgeItem> opt = findById(id);
        if (!opt.isPresent()) return false;
        KnowledgeItem item = opt.get();
        if (newTitle != null && !newTitle.isEmpty()) item.setTitle(newTitle);
        if (newContent != null && !newContent.isEmpty()) item.setContent(newContent);
        if (newTags != null) item.setTags(newTags);
        save();
        return true;
    }

    public boolean delete(String id) throws IOException {
        boolean removed = items.removeIf(i -> i.getId().equals(id));
        if (removed) save();
        return removed;
    }

    public List<String> getAllTags() {
        return items.stream()
            .flatMap(i -> i.getTags().stream())
            .distinct()
            .sorted()
            .collect(Collectors.toList());
    }

    private void load() throws IOException {
        if (!Files.exists(dataFile)) return;
        List<String> lines = Files.readAllLines(dataFile, StandardCharsets.UTF_8);
        for (String line : lines) {
            if (line.trim().isEmpty()) continue;
            KnowledgeItem item = KnowledgeItem.fromFileString(line);
            if (item != null) items.add(item);
        }
    }

    private void save() throws IOException {
        List<String> lines = items.stream()
            .map(KnowledgeItem::toFileString)
            .collect(Collectors.toList());
        Files.write(dataFile, lines, StandardCharsets.UTF_8,
            StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
    }
}

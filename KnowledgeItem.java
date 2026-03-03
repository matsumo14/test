import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class KnowledgeItem {
    private final String id;
    private String title;
    private String content;
    private List<String> tags;
    private final LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private static final DateTimeFormatter FORMATTER =
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public KnowledgeItem(String title, String content, List<String> tags) {
        this.id = UUID.randomUUID().toString().substring(0, 8);
        this.title = title;
        this.content = content;
        this.tags = new ArrayList<>(tags);
        this.createdAt = LocalDateTime.now();
        this.updatedAt = this.createdAt;
    }

    public KnowledgeItem(String id, String title, String content,
                         List<String> tags, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.title = title;
        this.content = content;
        this.tags = new ArrayList<>(tags);
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getContent() { return content; }
    public List<String> getTags() { return new ArrayList<>(tags); }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }

    public void setTitle(String title) {
        this.title = title;
        this.updatedAt = LocalDateTime.now();
    }

    public void setContent(String content) {
        this.content = content;
        this.updatedAt = LocalDateTime.now();
    }

    public void setTags(List<String> tags) {
        this.tags = new ArrayList<>(tags);
        this.updatedAt = LocalDateTime.now();
    }

    public boolean matchesQuery(String query) {
        String lower = query.toLowerCase();
        return title.toLowerCase().contains(lower)
            || content.toLowerCase().contains(lower)
            || tags.stream().anyMatch(t -> t.toLowerCase().contains(lower));
    }

    public String toFileString() {
        String tagStr = String.join(",", tags);
        return id + "|" + title + "|" + content.replace("\n", "\\n")
            + "|" + tagStr + "|" + createdAt.format(FORMATTER)
            + "|" + updatedAt.format(FORMATTER);
    }

    public static KnowledgeItem fromFileString(String line) {
        String[] parts = line.split("\\|", 6);
        if (parts.length < 6) return null;
        String id = parts[0];
        String title = parts[1];
        String content = parts[2].replace("\\n", "\n");
        List<String> tags = new ArrayList<>();
        if (!parts[3].isEmpty()) {
            for (String t : parts[3].split(",")) {
                tags.add(t.trim());
            }
        }
        LocalDateTime createdAt = LocalDateTime.parse(parts[4], FORMATTER);
        LocalDateTime updatedAt = LocalDateTime.parse(parts[5], FORMATTER);
        return new KnowledgeItem(id, title, content, tags, createdAt, updatedAt);
    }

    @Override
    public String toString() {
        return String.format("[%s] %s (タグ: %s) | 作成: %s | 更新: %s",
            id, title, tags.isEmpty() ? "なし" : String.join(", ", tags),
            createdAt.format(FORMATTER), updatedAt.format(FORMATTER));
    }
}

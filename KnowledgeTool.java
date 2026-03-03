import java.io.IOException;
import java.util.*;

/**
 * ナレッジ管理ツール - CLIエントリポイント
 *
 * 使用方法:
 *   java KnowledgeTool add <タイトル> <内容> [タグ1,タグ2,...]
 *   java KnowledgeTool list
 *   java KnowledgeTool search <キーワード>
 *   java KnowledgeTool tag <タグ名>
 *   java KnowledgeTool tags
 *   java KnowledgeTool show <ID>
 *   java KnowledgeTool update <ID> [--title <タイトル>] [--content <内容>] [--tags <タグ1,タグ2>]
 *   java KnowledgeTool delete <ID>
 */
public class KnowledgeTool {
    private static final String DATA_FILE = "knowledge.dat";

    public static void main(String[] args) {
        if (args.length == 0) {
            printUsage();
            return;
        }

        try {
            KnowledgeManager manager = new KnowledgeManager(DATA_FILE);
            String command = args[0].toLowerCase();

            switch (command) {
                case "add":
                    handleAdd(manager, args);
                    break;
                case "list":
                    handleList(manager);
                    break;
                case "search":
                    handleSearch(manager, args);
                    break;
                case "tag":
                    handleFindByTag(manager, args);
                    break;
                case "tags":
                    handleAllTags(manager);
                    break;
                case "show":
                    handleShow(manager, args);
                    break;
                case "update":
                    handleUpdate(manager, args);
                    break;
                case "delete":
                    handleDelete(manager, args);
                    break;
                default:
                    System.err.println("不明なコマンド: " + command);
                    printUsage();
            }
        } catch (IOException e) {
            System.err.println("エラー: " + e.getMessage());
        }
    }

    private static void handleAdd(KnowledgeManager manager, String[] args) throws IOException {
        if (args.length < 3) {
            System.err.println("使用方法: add <タイトル> <内容> [タグ1,タグ2,...]");
            return;
        }
        String title = args[1];
        String content = args[2];
        List<String> tags = new ArrayList<>();
        if (args.length >= 4) {
            for (String t : args[3].split(",")) {
                String trimmed = t.trim();
                if (!trimmed.isEmpty()) tags.add(trimmed);
            }
        }
        KnowledgeItem item = manager.add(title, content, tags);
        System.out.println("追加しました: " + item);
    }

    private static void handleList(KnowledgeManager manager) {
        List<KnowledgeItem> all = manager.findAll();
        if (all.isEmpty()) {
            System.out.println("ナレッジが登録されていません。");
            return;
        }
        System.out.println("=== ナレッジ一覧 (" + all.size() + "件) ===");
        for (KnowledgeItem item : all) {
            System.out.println(item);
        }
    }

    private static void handleSearch(KnowledgeManager manager, String[] args) {
        if (args.length < 2) {
            System.err.println("使用方法: search <キーワード>");
            return;
        }
        String query = args[1];
        List<KnowledgeItem> results = manager.search(query);
        if (results.isEmpty()) {
            System.out.println("「" + query + "」に一致するナレッジはありません。");
            return;
        }
        System.out.println("=== 検索結果: \"" + query + "\" (" + results.size() + "件) ===");
        for (KnowledgeItem item : results) {
            System.out.println(item);
        }
    }

    private static void handleFindByTag(KnowledgeManager manager, String[] args) {
        if (args.length < 2) {
            System.err.println("使用方法: tag <タグ名>");
            return;
        }
        String tag = args[1];
        List<KnowledgeItem> results = manager.findByTag(tag);
        if (results.isEmpty()) {
            System.out.println("タグ「" + tag + "」のナレッジはありません。");
            return;
        }
        System.out.println("=== タグ: " + tag + " (" + results.size() + "件) ===");
        for (KnowledgeItem item : results) {
            System.out.println(item);
        }
    }

    private static void handleAllTags(KnowledgeManager manager) {
        List<String> tags = manager.getAllTags();
        if (tags.isEmpty()) {
            System.out.println("タグが登録されていません。");
            return;
        }
        System.out.println("=== 登録済みタグ (" + tags.size() + "件) ===");
        for (String tag : tags) {
            System.out.println("  #" + tag);
        }
    }

    private static void handleShow(KnowledgeManager manager, String[] args) {
        if (args.length < 2) {
            System.err.println("使用方法: show <ID>");
            return;
        }
        manager.findById(args[1]).ifPresent(item -> {
            System.out.println("=== " + item.getTitle() + " ===");
            System.out.println("ID      : " + item.getId());
            System.out.println("タグ    : " + (item.getTags().isEmpty() ? "なし" : String.join(", ", item.getTags())));
            System.out.println("作成日時: " + item.getCreatedAt());
            System.out.println("更新日時: " + item.getUpdatedAt());
            System.out.println("---");
            System.out.println(item.getContent());
        });
        if (!manager.findById(args[1]).isPresent()) {
            System.out.println("ID「" + args[1] + "」のナレッジが見つかりません。");
        }
    }

    private static void handleUpdate(KnowledgeManager manager, String[] args) throws IOException {
        if (args.length < 2) {
            System.err.println("使用方法: update <ID> [--title <タイトル>] [--content <内容>] [--tags <タグ1,タグ2>]");
            return;
        }
        String id = args[1];
        String newTitle = null;
        String newContent = null;
        List<String> newTags = null;

        for (int i = 2; i < args.length - 1; i++) {
            switch (args[i]) {
                case "--title":
                    newTitle = args[++i];
                    break;
                case "--content":
                    newContent = args[++i];
                    break;
                case "--tags":
                    newTags = new ArrayList<>();
                    for (String t : args[++i].split(",")) {
                        String trimmed = t.trim();
                        if (!trimmed.isEmpty()) newTags.add(trimmed);
                    }
                    break;
            }
        }

        boolean updated = manager.update(id, newTitle, newContent, newTags);
        if (updated) {
            System.out.println("更新しました: " + manager.findById(id).get());
        } else {
            System.out.println("ID「" + id + "」のナレッジが見つかりません。");
        }
    }

    private static void handleDelete(KnowledgeManager manager, String[] args) throws IOException {
        if (args.length < 2) {
            System.err.println("使用方法: delete <ID>");
            return;
        }
        String id = args[1];
        boolean deleted = manager.delete(id);
        if (deleted) {
            System.out.println("削除しました: ID=" + id);
        } else {
            System.out.println("ID「" + id + "」のナレッジが見つかりません。");
        }
    }

    private static void printUsage() {
        System.out.println("ナレッジ管理ツール");
        System.out.println();
        System.out.println("コマンド:");
        System.out.println("  add <タイトル> <内容> [タグ1,タグ2,...]  ナレッジを追加");
        System.out.println("  list                                      一覧表示");
        System.out.println("  search <キーワード>                       キーワード検索");
        System.out.println("  tag <タグ名>                              タグで絞り込み");
        System.out.println("  tags                                      タグ一覧表示");
        System.out.println("  show <ID>                                 詳細表示");
        System.out.println("  update <ID> [--title T] [--content C] [--tags T1,T2]  更新");
        System.out.println("  delete <ID>                               削除");
    }
}

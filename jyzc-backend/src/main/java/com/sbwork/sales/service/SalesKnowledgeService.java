package com.sbwork.sales.service;

import com.sbwork.sales.form.SalesKnowledgeForm;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

/**
 * 读取 jyzc-sales 目录里的 Markdown 笔记，不写入数据库。
 */
@Service
public class SalesKnowledgeService {

    @Value("${sales.knowledge-dir:../jyzc-sales}")
    private String knowledgeDir;

    public List<SalesKnowledgeForm> list() {
        List<SalesKnowledgeForm> result = new ArrayList<>();
        Path root = root();
        if (root == null) {
            return result;
        }
        try (Stream<Path> walk = Files.walk(root)) {
            walk.filter(path -> Files.isRegularFile(path) && path.getFileName().toString().toLowerCase().endsWith(".md"))
                    .sorted(Comparator.comparing(path -> relative(root, path)))
                    .forEach(path -> {
                        SalesKnowledgeForm form = new SalesKnowledgeForm();
                        String rel = relative(root, path);
                        form.setPath(rel);
                        form.setFolder(folder(rel));
                        form.setTitle(titleOf(path, rel));
                        result.add(form);
                    });
        } catch (IOException ignored) {
            return result;
        }
        return result;
    }

    public SalesKnowledgeForm detail(String path) {
        Path root = root();
        if (root == null || StringUtils.isBlank(path)) {
            return null;
        }
        Path file = root.resolve(path.trim().replace('\\', '/')).normalize();
        if (!file.startsWith(root) || !Files.isRegularFile(file) || !file.getFileName().toString().toLowerCase().endsWith(".md")) {
            return null;
        }
        try {
            String rel = relative(root, file);
            SalesKnowledgeForm form = new SalesKnowledgeForm();
            form.setPath(rel);
            form.setFolder(folder(rel));
            form.setTitle(titleOf(file, rel));
            form.setContent(new String(Files.readAllBytes(file), StandardCharsets.UTF_8));
            return form;
        } catch (IOException ignored) {
            return null;
        }
    }

    private Path root() {
        Path path = Paths.get(knowledgeDir);
        if (!path.isAbsolute()) {
            path = Paths.get(System.getProperty("user.dir")).resolve(path);
        }
        path = path.normalize();
        return Files.isDirectory(path) ? path : null;
    }

    private String relative(Path root, Path file) {
        return root.relativize(file).toString().replace('\\', '/');
    }

    private String folder(String relative) {
        int slash = relative.lastIndexOf('/');
        return slash < 0 ? "笔记" : relative.substring(0, slash);
    }

    private String titleOf(Path file, String relative) {
        try {
            List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
            for (String line : lines) {
                String text = line == null ? "" : line.trim();
                if (text.startsWith("#")) {
                    return text.replaceFirst("^#+\\s*", "").trim();
                }
            }
        } catch (IOException ignored) {
            // 读不到标题时用文件名
        }
        String name = relative.substring(relative.lastIndexOf('/') + 1);
        return name.replaceFirst("\\.md$", "");
    }
}

package org.dromara.business.review.core;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * AC 自动机（Aho-Corasick）多模式匹配。
 * 一次扫描文本同时命中所有已加载的敏感词，时间复杂度 O(文本长度 + 命中数)。
 * 自研实现：Trie 树 + BFS 构建失败指针。
 */
public class AcAutomaton {

    /** Trie 节点 */
    private static class Node {
        /** 子节点：字符 -> 节点下标 */
        Map<Character, Integer> next = new HashMap<>();
        /** 失败指针（失配时跳转的节点下标） */
        int fail = 0;
        /** 以该节点结尾的模式串下标列表（一个节点可对应多个模式） */
        List<Integer> outputs = new ArrayList<>();
    }

    private final List<Node> nodes = new ArrayList<>();
    private final List<String> patterns = new ArrayList<>();

    public AcAutomaton() {
        nodes.add(new Node()); // 根节点 0
    }

    /** 加载模式串（构建期调用，可重复调用后统一 build） */
    public void addPattern(String word) {
        if (word == null || word.isEmpty()) {
            return;
        }
        int cur = 0;
        for (char c : word.toCharArray()) {
            Integer nxt = nodes.get(cur).next.get(c);
            if (nxt == null) {
                nxt = nodes.size();
                nodes.add(new Node());
                nodes.get(cur).next.put(c, nxt);
            }
            cur = nxt;
        }
        patterns.add(word);
        nodes.get(cur).outputs.add(patterns.size() - 1);
    }

    /** 构建失败指针（BFS） */
    public void build() {
        Deque<Integer> queue = new ArrayDeque<>();
        Node root = nodes.get(0);
        // 第一层节点的 fail 指向根
        for (int child : root.next.values()) {
            nodes.get(child).fail = 0;
            queue.offer(child);
        }
        while (!queue.isEmpty()) {
            int cur = queue.poll();
            Node curNode = nodes.get(cur);
            for (Map.Entry<Character, Integer> e : curNode.next.entrySet()) {
                char c = e.getKey();
                int child = e.getValue();
                // 求 child 的 fail：沿 cur 的 fail 链找第一个有 c 子节点的节点
                int f = curNode.fail;
                while (f != 0 && !nodes.get(f).next.containsKey(c)) {
                    f = nodes.get(f).fail;
                }
                Integer target = nodes.get(f).next.get(c);
                nodes.get(child).fail = (target != null && target != child) ? target : 0;
                // 继承 fail 节点的输出（保证后缀匹配也能被报告）
                nodes.get(child).outputs.addAll(nodes.get(nodes.get(child).fail).outputs);
                queue.offer(child);
            }
        }
    }

    /** 单次命中结果 */
    public record Hit(String word, int start, int end) {
    }

    /** 扫描文本，返回全部命中（word + 在文本中的 [start, end) 区间） */
    public List<Hit> match(String text) {
        List<Hit> hits = new ArrayList<>();
        if (text == null || text.isEmpty()) {
            return hits;
        }
        int cur = 0;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            while (cur != 0 && !nodes.get(cur).next.containsKey(c)) {
                cur = nodes.get(cur).fail;
            }
            Integer nxt = nodes.get(cur).next.get(c);
            cur = (nxt != null) ? nxt : 0;
            for (int patternIdx : nodes.get(cur).outputs) {
                String word = patterns.get(patternIdx);
                hits.add(new Hit(word, i - word.length() + 1, i + 1));
            }
        }
        return hits;
    }

    public int patternCount() {
        return patterns.size();
    }
}

package com.sbwork.sales.support;

import java.util.ArrayList;
import java.util.List;

/**
 * 评论不入库规则。以后要加的规则写在 rules() 里。
 */
public final class DyCommentDropRules {

    private DyCommentDropRules() {
    }

    public static boolean drop(String content, String nickname, String ipLocation) {
        for (Rule rule : rules()) {
            if (rule.matches(content, nickname, ipLocation)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 新规则加在这个方法里。命中任意一条就不入库。
     */
    private static List<Rule> rules() {
        List<Rule> rules = new ArrayList<Rule>();
        rules.add(contentContains("买房"));
        return rules;
    }

    private static Rule contentContains(final String word) {
        return new Rule() {
            @Override
            public boolean matches(String content, String nickname, String ipLocation) {
                return contains(content, word);
            }
        };
    }

    private static boolean contains(String text, String word) {
        return text != null && word != null && !word.isEmpty() && text.contains(word);
    }

    private interface Rule {
        boolean matches(String content, String nickname, String ipLocation);
    }
}

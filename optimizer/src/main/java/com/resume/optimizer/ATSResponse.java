package com.resume.optimizer;

import java.util.Set;

public class ATSResponse {

    private int score;
    private Set<String> matched;
    private Set<String> missing;
    private String aiRewrite;

    public ATSResponse(int score, Set<String> matched, Set<String> missing) {
        this.score = score;
        this.matched = matched;
        this.missing = missing;
    }


    public int getScore() {
        return score;
    }

    public Set<String> getMatched() {
        return matched;
    }

    public Set<String> getMissing() {
        return missing;
    }
}
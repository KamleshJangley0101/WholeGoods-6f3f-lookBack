package com.jlg.gateway.wholegoods.dto.atg;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class AtgFaultCodeResultDTO {

    private List<AtgKnowledgeArticleDTO> knowledgeArticleUrls;
    private String knowledgeArticleUrl;
    private String code;
    private boolean knowledgeArticleExists;

    public List<AtgKnowledgeArticleDTO> getKnowledgeArticleUrls() {
        return knowledgeArticleUrls;
    }

    public void setKnowledgeArticleUrls(List<AtgKnowledgeArticleDTO> knowledgeArticleUrls) {
        this.knowledgeArticleUrls = knowledgeArticleUrls;
    }

    public String getKnowledgeArticleUrl() {
        return knowledgeArticleUrl;
    }

    public void setKnowledgeArticleUrl(String knowledgeArticleUrl) {
        this.knowledgeArticleUrl = knowledgeArticleUrl;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public boolean isKnowledgeArticleExists() {
        return knowledgeArticleExists;
    }

    public void setKnowledgeArticleExists(boolean knowledgeArticleExists) {
        this.knowledgeArticleExists = knowledgeArticleExists;
    }
}

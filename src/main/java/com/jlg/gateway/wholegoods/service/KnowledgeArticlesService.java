package com.jlg.gateway.wholegoods.service;

import com.jlg.gateway.wholegoods.dto.atg.AtgFaultCodesRequestDTO;
import com.jlg.gateway.wholegoods.dto.atg.AtgKnowledgeArticleResponseDTO;
import com.jlg.gateway.wholegoods.dto.knowledgeArticle.KaRecord;
import com.jlg.gateway.wholegoods.dto.knowledgeArticle.KnowledgeArticleResponseDTO;
import com.jlg.gateway.wholegoods.service.clients.AtgClient;
import com.jlg.gateway.wholegoods.service.clients.SalesForceClient;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class KnowledgeArticlesService {

    @Autowired
    SalesForceClient salesForceClient;

    @Autowired
    AtgClient atgClient;

    public KnowledgeArticleResponseDTO getKnowledgeArticles() {
        KnowledgeArticleResponseDTO response = salesForceClient.getKnowledgeArticles(Optional.empty());
        List<KaRecord> records = new ArrayList<>();
        if(response != null){
            records.addAll(response.getRecords());
        }
        String nextUrl = null;
        String urlUuid = null;

        while(response != null && !response.isDone()){
            nextUrl = response.getNextRecordsUrl();
            urlUuid = nextUrl.substring(nextUrl.lastIndexOf("/") + 1).trim();
            response = salesForceClient.getKnowledgeArticles(Optional.ofNullable(urlUuid));
            if(response != null){
                records.addAll(response.getRecords());
            }
        }
        response.setRecords(records);
        return response;
    }



    public AtgKnowledgeArticleResponseDTO getKnowledgeArticlesForFaultCodes(AtgFaultCodesRequestDTO request) {
        return atgClient.getKnowledgeArticlesForFaultCodes(request);
    }
}

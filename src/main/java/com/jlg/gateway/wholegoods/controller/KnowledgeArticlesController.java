package com.jlg.gateway.wholegoods.controller;

import com.jlg.gateway.wholegoods.WholeGoodsConstants;
import com.jlg.gateway.wholegoods.dto.atg.AtgFaultCodesRequestDTO;
import com.jlg.gateway.wholegoods.dto.atg.AtgKnowledgeArticleResponseDTO;
import com.jlg.gateway.wholegoods.dto.knowledgeArticle.KnowledgeArticleResponseDTO;
import com.jlg.gateway.wholegoods.service.KnowledgeArticlesService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.annotation.Secured;
import org.springframework.web.bind.annotation.*;

@RestController
public class KnowledgeArticlesController {
    private static Logger LOG = LoggerFactory.getLogger(KnowledgeArticlesController.class);

    @Autowired
    KnowledgeArticlesService knowledgeArticlesService;

    @Secured({WholeGoodsConstants.WHOLEGOODS_ADMIN_GROUP_ROLE, WholeGoodsConstants.SSIS_ADMIN_GROUP_ROLE, WholeGoodsConstants.WHOLEGOODS_AQUANTAPI_GROUP_ROLE})
    @RequestMapping(value = "/api/v1/knowledge-articles", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
    public @ResponseBody ResponseEntity<KnowledgeArticleResponseDTO> getKnowledgeArticles() {
        LOG.info("Received reequest to fetch Knowledge Articles");

        KnowledgeArticleResponseDTO response = knowledgeArticlesService.getKnowledgeArticles();
        return new ResponseEntity<KnowledgeArticleResponseDTO>(response, HttpStatus.OK);
    }

    @Secured({WholeGoodsConstants.WHOLEGOODS_COMLINK_GROUP_ROLE})
    @RequestMapping(value = "/api/v1/atg-knowledge-articles", method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
    public @ResponseBody ResponseEntity<AtgKnowledgeArticleResponseDTO> getAtgKnowledgeArticlesForFaultCodes(@RequestBody AtgFaultCodesRequestDTO request) {
        LOG.info("Received request to fetch ATG Knowledge Articles by fault codes");

        AtgKnowledgeArticleResponseDTO response = knowledgeArticlesService.getKnowledgeArticlesForFaultCodes(request);
        return new ResponseEntity<AtgKnowledgeArticleResponseDTO>(response, HttpStatus.OK);
    }
}

package com.jlg.gateway.wholegoods.dto.bom;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a node in the nested BOM (Bill of Materials) structure.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class BomNodeDTO {

    private String partNumber;
    private String description;
    private Integer quantity;
    private String uom;
    private List<BomNodeDTO> children;

    public BomNodeDTO() {
        this.children = new ArrayList<>();
    }

    public BomNodeDTO(String partNumber, String description) {
        this.partNumber = partNumber;
        this.description = description;
        this.children = new ArrayList<>();
    }

    public String getPartNumber() {
        return partNumber;
    }

    public void setPartNumber(String partNumber) {
        this.partNumber = partNumber;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public String getUom() {
        return uom;
    }

    public void setUom(String uom) {
        this.uom = uom;
    }

    public List<BomNodeDTO> getChildren() {
        return children;
    }

    public void setChildren(List<BomNodeDTO> children) {
        this.children = children;
    }

    public void addChild(BomNodeDTO child) {
        if (this.children == null) {
            this.children = new ArrayList<>();
        }
        this.children.add(child);
    }
}


package com.jlg.gateway.wholegoods.dto;

import java.io.Serializable;

public class DamARSearchProductJLGItem implements Serializable{

	private static final long serialVersionUID = -1901176985514229806L;
	private String label;
	private int id;
	private int treeNodeId;
	public String getLabel() {
		return label;
	}
	public void setLabel(String label) {
		this.label = label;
	}
	public int getId() {
		return id;
	}
	public void setId(int id) {
		this.id = id;
	}
	public int getTreeNodeId() {
		return treeNodeId;
	}
	public void setTreeNodeId(int treeNodeId) {
		this.treeNodeId = treeNodeId;
	}
	public DamARSearchProductJLGItem() {
		super();
	}
	public DamARSearchProductJLGItem(String label, int id, int treeNodeId) {
		super();
		this.label = label;
		this.id = id;
		this.treeNodeId = treeNodeId;
	}

}

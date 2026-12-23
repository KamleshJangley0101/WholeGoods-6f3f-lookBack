package com.jlg.gateway.wholegoods.vo;

import java.io.Serializable;

public class ProsUploadRequest implements Serializable{

	private static final long serialVersionUID = -2464147251650316067L;
	
	private String fileName;
	private byte[] fileData;
	
	public String getFileName() {
		return fileName;
	}
	public void setFileName(String fileName) {
		this.fileName = fileName;
	}
	public byte[] getFileData() {
		return fileData;
	}
	public void setFileData(byte[] fileData) {
		this.fileData = fileData;
	}
	
}

package com.jlg.gateway.wholegoods.dto;

import java.io.Serializable;

public class ProsNotifyOption implements Serializable {

	private static final long serialVersionUID = 1L;
	
	private ProsNotifyEmailOption notifEmail;
	
	public ProsNotifyEmailOption getNotifEmail() {
		return notifEmail;
	}
	public void setNotifEmail(ProsNotifyEmailOption notifEmail) {
		this.notifEmail = notifEmail;
	}

	
}

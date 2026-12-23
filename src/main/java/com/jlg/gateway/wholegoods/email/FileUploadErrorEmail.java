package com.jlg.gateway.wholegoods.email;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;


@Component
public class FileUploadErrorEmail extends EmailUtilCore {

	private static final Logger LOG = LoggerFactory.getLogger(FileUploadErrorEmail.class);
	
	@Value("${email.error.enabled:false}")
	private boolean errorEmailEnabled;
	@Value("${email.error.from:}")
    private String emailFrom;
	@Value("${email.error.to:}")
    private String emailTo;
		
	public void sendEmail(String fileName, String errorMessage){
		 String emailSubject = String.format("%s : PROS upload failed", fileName);
		
		 if(!errorEmailEnabled){
			LOG.info("Error emails are disabled");
		 }
		 else {
			sendMail(emailFrom, emailTo, emailSubject, errorMessage);
		 }
	}
	
}
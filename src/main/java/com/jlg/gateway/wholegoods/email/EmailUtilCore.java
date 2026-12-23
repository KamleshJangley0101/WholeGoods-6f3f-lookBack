package com.jlg.gateway.wholegoods.email;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import com.jlg.gateway.core.email.EmailService;
import javax.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import com.jlg.gateway.core.email.GraphMailClient;
import com.jlg.gateway.wholegoods.util.LogSanitizer;

@Component
public class EmailUtilCore {

    private static final Logger LOG = LoggerFactory.getLogger(EmailUtilCore.class);

    @Value("${ads.email.azure.secret}")
    private String secret;

    @Value("${ads.email.azure.clientId}")
    private String clientId;

    @Value("${ads.email.azure.tenantId}")
    private String tenantId;

    private EmailService emailService;

    @PostConstruct
    private void initializeEmailUtilCore() {
        GraphMailClient graphMailClient = new GraphMailClient(clientId,secret,tenantId);
        this.emailService = new EmailService(graphMailClient);
    }


    public void sendMail(String from, String to, String subject, String msg) {

        LOG.info("Sending email to {} . Subject : {}", to, subject);
        try{
            emailService.sendEmail("noreply_ADSServices@jlg.com",to.split(","), null, subject, msg);
            LOG.info("Email successfully sent to {} . Subject : {}", to, subject);
        }
        catch(Exception e){
            LOG.error("Sending email to {} . Subject : {}. Error : {}", to, subject, e);
        }
    }

    /**
     * Same as {@link #sendMail}, but reports the outcome.
     *
     * @param to comma-separated recipients
     * @return true when gateway-core accepted the email, false when it threw
     */
    public boolean sendMailWithResult(String to, String subject, String msg) {
        LOG.info("Sending email to {} . Subject : {}", LogSanitizer.sanitize(to), LogSanitizer.sanitize(subject));
        try {
            emailService.sendEmail("noreply_ADSServices@jlg.com", to.split(","), null, subject, msg);
            LOG.info("Email successfully sent to {} . Subject : {}", LogSanitizer.sanitize(to),
                    LogSanitizer.sanitize(subject));
            return true;
        }
        catch (Exception e) {
            LOG.error("Error sending email to {} . Subject : {}. Error : {}", LogSanitizer.sanitize(to),
                    LogSanitizer.sanitize(subject), LogSanitizer.sanitize(e.getMessage()));
            return false;
        }
    }

    /**
     * Sends an email with one file attachment through gateway-core
     * (EmailService.sendMailWithAttachmentByteArray, as used by MachineData).
     *
     * @param to comma-separated recipients
     * @return true when gateway-core accepted the email, false when it threw
     */
    public boolean sendMailWithAttachmentByteArray(String to, String subject, String msg, byte[] attachment,
            String fileName) {
        return sendMailWithAttachmentByteArray(to, null, subject, msg, attachment, fileName);
    }

    /**
     * Sends an email through gateway-core
     * (EmailService.sendMailWithAttachmentByteArray).
     *
     * @param to comma-separated recipients
     */
    public boolean sendMailWithAttachmentByteArray(String to, String cc, String subject, String msg,
            byte[] attachment, String fileName) {
        LOG.info("Sending email with attachment {} ({} bytes) to {} cc {} . Subject : {}",
                LogSanitizer.sanitize(fileName), attachment != null ? attachment.length : 0,
                LogSanitizer.sanitize(to), LogSanitizer.sanitize(cc), LogSanitizer.sanitize(subject));
        String[] ccArray = (cc == null || cc.isBlank()) ? null : cc.split(",");
        try {
            emailService.sendMailWithAttachmentByteArray("noreply_ADSServices@jlg.com", to.split(","), ccArray,
                    msg,subject, attachment, fileName);
            LOG.info("Email with attachment successfully sent to {} . Subject : {}", LogSanitizer.sanitize(to),
                    LogSanitizer.sanitize(subject));
            return true;
        }
        catch (Exception e) {
            LOG.error("Error sending email with attachment to {} . Subject : {}. Error : {}",
                    LogSanitizer.sanitize(to), LogSanitizer.sanitize(subject), LogSanitizer.sanitize(e.getMessage()));
            return false;
        }
    }
}

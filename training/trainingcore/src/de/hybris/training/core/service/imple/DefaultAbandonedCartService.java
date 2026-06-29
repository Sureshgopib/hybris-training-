package de.hybris.training.core.service.imple;

import de.hybris.platform.core.model.order.CartModel;
import de.hybris.training.core.dao.AbandonedCartDao;
import de.hybris.training.core.dto.AbandonedCartData;
import de.hybris.training.core.service.AbandonedCartService;
import org.apache.log4j.Logger;

import javax.mail.Message;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Properties;

public class DefaultAbandonedCartService implements AbandonedCartService {

    private static final Logger LOG = Logger.getLogger(DefaultAbandonedCartService.class);

    // ⚠ NOTE: SimpleDateFormat is not thread-safe, but kept for simplicity
    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd HH:mm");


    private AbandonedCartDao abandonedCartDao;
    private String smtpHost;
    private String smtpPort;
    private String fromEmail;

    //Find abandoned carts and convert to DTOs

    @Override
    public List<AbandonedCartData> findAbandonedCarts(final int abandonedDays) {

        LOG.info("[AbandonedCartService] Finding carts abandoned for " + abandonedDays + " days");

        final List<CartModel> cartModels = abandonedCartDao.findAbandonedCarts(abandonedDays);

        LOG.info("[AbandonedCartService] Found " + cartModels.size() + " carts — converting to DTOs");

        final List<AbandonedCartData> result = new ArrayList<>();

        for (final CartModel cart : cartModels) {
            result.add(convertToDto(cart));
        }

        return result;
    }

    //Send report (UPDATED for fromAddress + toAddress

    @Override
    public void sendReportToBusinessTeam(final List<AbandonedCartData> carts,
                                         final String fromAddress,
                                         final String toAddress,
                                         final int abandonedDays) {

        LOG.info("[AbandonedCartService] Sending report from: " + fromAddress + " to: " + toAddress);

        if (toAddress == null || toAddress.isEmpty()) {
            throw new IllegalArgumentException("toAddress cannot be null or empty");
        }

        try {
            final String emailBody = buildEmailReport(carts, abandonedDays);

            final String subject = String.format(
                    "Abandoned Cart Report — %d carts found (%s)",
                    carts.size(),
                    DATE_FORMAT.format(new Date())
            );

            sendEmail(fromAddress, toAddress, subject, emailBody);

            LOG.info("[AbandonedCartService] Email sent successfully to: " + toAddress);
        }
        catch (final Exception e) {
            LOG.error("[AbandonedCartService] Failed to send email: " + e.getMessage(), e);
            throw new RuntimeException("Failed to send abandoned cart report", e);
        }
    }

    //Convert CartModel → DTO


    private AbandonedCartData convertToDto(final CartModel cart) {

        final AbandonedCartData data = new AbandonedCartData();

        data.setCartCode(cart.getCode());

        if (cart.getUser() != null) {
            data.setCustomerName(cart.getUser().getName());
            data.setCustomerEmail(cart.getUser().getUid());
        } else {
            data.setCustomerName("Unknown");
            data.setCustomerEmail("-");
        }

        data.setTotalPrice(cart.getTotalPrice() != null ? cart.getTotalPrice() : 0.0);

        data.setCurrency(cart.getCurrency() != null ? cart.getCurrency().getIsocode() : "USD");

        data.setItemCount(cart.getEntries() != null ? cart.getEntries().size() : 0);

        data.setLastModified(cart.getModifiedtime());

        if (cart.getModifiedtime() != null) {
            long diffMs = new Date().getTime() - cart.getModifiedtime().getTime();
            int diffDays = (int) (diffMs / (1000 * 60 * 60 * 24));
            data.setDaysSinceModified(diffDays);
        }

        LOG.debug("[AbandonedCartService] Converted cart: " + data);

        return data;
    }





    private String buildEmailReport(final List<AbandonedCartData> carts,
                                    final int abandonedDays) {

        final StringBuilder sb = new StringBuilder();

        sb.append("<!DOCTYPE html><html><body>");
        sb.append("<h2 style='color:#333;font-family:Arial'>Abandoned Cart Report</h2>");

        sb.append("<p style='font-family:Arial;color:#555'>")
                .append("Generated on: <b>")
                .append(DATE_FORMAT.format(new Date()))
                .append("</b><br>")
                .append("Carts not modified in the last <b>")
                .append(abandonedDays)
                .append(" days</b><br>")
                .append("Total abandoned carts found: <b>")
                .append(carts.size())
                .append("</b></p>");

        double totalValue = carts.stream()
                .mapToDouble(c -> c.getTotalPrice() != null ? c.getTotalPrice() : 0.0)
                .sum();

        sb.append("<p style='font-family:Arial;color:#555'>")
                .append("Total cart value: <b>")
                .append(String.format("%.2f", totalValue))
                .append("</b></p>");

        sb.append("<table border='1' cellpadding='10' cellspacing='0' ")
                .append("style='border-collapse:collapse;width:100%;font-family:Arial;font-size:13px'>")
                .append("<thead><tr style='background:#4A90D9;color:#fff'>")
                .append("<th>Cart Code</th>")
                .append("<th>Customer Name</th>")
                .append("<th>Customer Email</th>")
                .append("<th>Total Price</th>")
                .append("<th>Items</th>")
                .append("<th>Last Modified</th>")
                .append("<th>Days Abandoned</th>")
                .append("</tr></thead><tbody>");

        boolean alternate = false;

        for (final AbandonedCartData cart : carts) {

            String rowColor = alternate ? "#f9f9f9" : "#ffffff";
            alternate = !alternate;

            if (cart.getDaysSinceModified() != null && cart.getDaysSinceModified() > 30) {
                rowColor = "#fff3cd";
            }

            sb.append("<tr style='background:").append(rowColor).append("'>")
                    .append("<td>").append(safe(cart.getCartCode())).append("</td>")
                    .append("<td>").append(safe(cart.getCustomerName())).append("</td>")
                    .append("<td>").append(safe(cart.getCustomerEmail())).append("</td>")
                    .append("<td>")
                    .append(cart.getTotalPrice() != null
                            ? String.format("%.2f %s", cart.getTotalPrice(), safe(cart.getCurrency()))
                            : "0.00")
                    .append("</td>")
                    .append("<td>").append(cart.getItemCount() != null ? cart.getItemCount() : 0).append("</td>")
                    .append("<td>")
                    .append(cart.getLastModified() != null
                            ? DATE_FORMAT.format(cart.getLastModified()) : "-")
                    .append("</td>")
                    .append("<td>")
                    .append(cart.getDaysSinceModified() != null
                            ? cart.getDaysSinceModified() + " days" : "-")
                    .append("</td>")
                    .append("</tr>");
        }

        sb.append("</tbody></table>");
        sb.append("<br><p style='font-family:Arial;color:#999;font-size:12px'>")
                .append("This is an automated report generated by Hybris AbandonedCartJob.")
                .append("</p></body></html>");

        return sb.toString();
    }

    // Step 5 — SMTP

    private void sendEmail(final String from,
                           final String to,
                           final String subject,
                           final String htmlBody) throws Exception {

        final Properties props = new Properties();
        props.put("mail.smtp.host", smtpHost != null ? smtpHost : "localhost");
        props.put("mail.smtp.port", smtpPort != null ? smtpPort : "2525");
        props.put("mail.smtp.auth", "false");

        final Session session = Session.getInstance(props);
        final Message message = new MimeMessage(session);

        message.setFrom(new InternetAddress(
                (from != null && !from.isEmpty()) ? from : fromEmail));

        message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(to));
        message.setSubject(subject);
        message.setContent(htmlBody, "text/html; charset=utf-8");

        Transport.send(message);

        LOG.info("[AbandonedCartService] SMTP send complete.");
    }


    // Helper
    private String safe(final String value) {
        return value != null ? value : "-";
    }

    // Spring setters
    public void setAbandonedCartDao(final AbandonedCartDao abandonedCartDao) {
        this.abandonedCartDao = abandonedCartDao;
    }

    public void setSmtpHost(final String smtpHost) {
        this.smtpHost = smtpHost;
    }

    public void setSmtpPort(final String smtpPort) {
        this.smtpPort = smtpPort;
    }

    public void setFromEmail(final String fromEmail) {
        this.fromEmail = fromEmail;
    }
}
import de.hybris.platform.acceleratorservices.email.EmailService;
import de.hybris.platform.acceleratorservices.email.impl.DefaultEmailService;
import de.hybris.platform.acceleratorservices.model.email.EmailAddressModel;
import de.hybris.platform.acceleratorservices.model.email.EmailAttachmentModel;
import de.hybris.platform.acceleratorservices.model.email.EmailMessageModel;
import de.hybris.platform.core.model.order.AbstractOrderEntryModel;
import de.hybris.platform.core.model.order.OrderModel;
import de.hybris.platform.core.model.user.AddressModel;
import de.hybris.platform.cronjob.enums.CronJobResult;
import de.hybris.platform.cronjob.enums.CronJobStatus;
import de.hybris.platform.servicelayer.cronjob.AbstractJobPerformable;
import de.hybris.platform.servicelayer.cronjob.PerformResult
import de.hybris.platform.servicelayer.search.FlexibleSearchQuery
import de.hybris.platform.servicelayer.search.SearchResult;
import de.hybris.training.core.model.OrdersReportCronJobModel;
import de.hybris.training.core.service.OrderReportService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Files;
import java.io.File;
import java.io.*;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.Date;
import java.util.List;

int days = cronjob.getNumberOfDays();

Date date = Date.from(
        LocalDateTime.now()
                .minusDays(days)
                .atZone(ZoneId.systemDefault())
                .toInstant()
);

final  String query = "SELECT {" + OrderModel.PK + "}FROM {Order AS o} WHERE {o.creationtime} <= ?date";

FlexibleSearchQuery fsq = new FlexibleSearchQuery(query);
fsq.addQueryParameter("date", date);

SearchResult<OrderModel> result = getFlexibleSearchService().search(fsq);
return result.getResult();

 File generateCsv(List<OrderModel> orders) {
    try {

        File file = File.createTempFile("orders-report", ".csv");
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {

            writer.write("DeliveryMode,User,DeliveryAddress,TotalPrice,Delivery_Address,tax_Amt,description,productCode,productName");
            writer.newLine();

            for (OrderModel order : orders) {

                String deliveryMode = order.getDeliveryMode() != null ? order.getDeliveryMode().getCode() : "";

                String user = order.getUser() != null ? order.getUser().getUid() : "";

                String address = order.getDeliveryAddress() != null ? order.getDeliveryAddress().getStreetname() : "";
                double price = order.getTotalPrice() != null ? order.getTotalPrice() : 0.0;

                AddressModel deliveryaddress = order.getDeliveryAddress() != null ? order.getDeliveryAddress() : null;
                double taxamt = order.getTotalTax() != null ? order.getTotalTax() : 0.0;
                String description = order.getDescription() != null ? order.getDescription() : null;


                String productcode = "";
                String productname = "";
                if (order.getEntries() != null) {
                    for (AbstractOrderEntryModel entry : order.getEntries()) {
                        productcode = entry.getProduct() != null ? entry.getProduct().getCode() : "";
                        productname = entry.getProduct() != null ? entry.getProduct().getName() : "";

                        writer.write(deliveryMode + "," + user + "," + address + "," + price + "," + deliveryaddress + "," + taxamt + "," + description + "," + productcode + "," + productname);
                        writer.newLine();
                    }
                }


            }
        }
        return file;

    } catch (IOException e) {
        LOG.error("Error while writing CSV file", e);
        return null;
    }
}
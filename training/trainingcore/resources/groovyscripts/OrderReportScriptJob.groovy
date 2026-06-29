import de.hybris.platform.core.model.order.AbstractOrderEntryModel
import de.hybris.platform.core.model.order.OrderModel
import de.hybris.platform.core.model.user.AddressModel
import de.hybris.platform.servicelayer.search.FlexibleSearchQuery
import de.hybris.training.core.model.OrdersReportCronJobModel

import java.time.LocalDateTime
import java.time.ZoneId

def ordersReportService=spring.getBean("ordersReportService")
def query = "select {pk} from {OrdersReportCronJob}"
FlexibleSearchQuery flexi=new FlexibleSearchQuery(query)
OrdersReportCronJobModel cronjob = flexibleSearchService.search(flexi).getResult().get(0)

int days =cronjob.getNumberOfDays();


Date date = Date.from(
        LocalDateTime.now()
                .minusDays(days)
                .atZone(ZoneId.systemDefault())
                .toInstant()
);


List<OrderModel> orders = ordersReportService.getOrdersModifiedBefore(date);

File csvFile = generateCsv(orders);
println "File Generated"
private File generateCsv(List<OrderModel> orders) {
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
        println "File Generated"
        return file;

    } catch (IOException e) {
        LOG.error("Error while writing CSV file", e);
        return null;
    }
}
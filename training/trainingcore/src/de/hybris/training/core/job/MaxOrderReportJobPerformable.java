package de.hybris.training.core.job;

import de.hybris.platform.core.model.product.ProductModel;
import de.hybris.platform.cronjob.enums.CronJobResult;
import de.hybris.platform.cronjob.enums.CronJobStatus;
import de.hybris.platform.servicelayer.cronjob.AbstractJobPerformable;
import de.hybris.platform.servicelayer.cronjob.PerformResult;
import de.hybris.training.core.model.MaxOrderProductCronJobModel;
import de.hybris.training.core.service.imple.MaxOrderService;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Date;
import java.util.List;

public class MaxOrderReportJobPerformable extends AbstractJobPerformable<MaxOrderProductCronJobModel> {

    private static final Logger LOGGER = LoggerFactory.getLogger(MaxOrderReportJobPerformable.class);

    private  final MaxOrderService maxOrderService;

    public MaxOrderReportJobPerformable(MaxOrderService maxOrderService)
    {

        this.maxOrderService = maxOrderService;
    }

    @Override
    public PerformResult perform(MaxOrderProductCronJobModel maxOrderProductCronJobModel)
    {
      Date from=  maxOrderProductCronJobModel.getStartDate();
      Date to=  maxOrderProductCronJobModel.getEndDate();
      List<ProductModel> maxProduct = maxOrderService.getMaxOrderedProductBetweenDates(from,to);
        try {
         File file=generateCSV(maxProduct);
            return new PerformResult(CronJobResult.SUCCESS, CronJobStatus.FINISHED);
        } catch (IOException e) {
            LOGGER.error("error while creating a file", e);
            return new PerformResult(CronJobResult.ERROR, CronJobStatus.ABORTED);
        }

    }

    private File generateCSV(List<ProductModel> maxProduct) throws IOException {
        LOGGER.info("Generating CSV file...");
        XSSFWorkbook workbook=new XSSFWorkbook();
        XSSFSheet sheet=workbook.createSheet("MostSoldProducts");
        int rownum=0;
        Row headerRow=sheet.createRow(rownum++);
         String[] headers=new String[]{"serialno","productId","productName","quantity"};
        int headercellnum=0;
         for(int i=0;i<headers.length;i++)
         {

             headerRow.createCell(headercellnum++).setCellValue(headers[i]);
         }
         int serialno=1;
         for(ProductModel product:maxProduct)
         {
             Row row = sheet.createRow(rownum++);
             int cellnum=0;
             row.createCell(cellnum++).setCellValue(serialno++);
             row.createCell(cellnum++).setCellValue(product.getCode());
             row.createCell(cellnum++).setCellValue(product.getName()!=null?product.getName():"");
             Integer maxQty = product.getMaxOrderQuantity();
             row.createCell(cellnum).setCellValue(maxQty != null ? maxQty : 0);
         }


        File file = File.createTempFile("MaxOrderReport_", ".xlsx");
         try (FileOutputStream outputStream = new FileOutputStream(file)) {
            workbook.write(outputStream);
            LOGGER.info("CSV file generated successfully: {}", file.getAbsolutePath());
        } catch (IOException e) {
            LOGGER.error("error while creating a file", e);
        }
        workbook.close();
        return file;
    }


}

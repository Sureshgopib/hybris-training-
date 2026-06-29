package de.hybris.training.core.job;

import de.hybris.platform.core.model.order.OrderModel;
import de.hybris.platform.cronjob.enums.CronJobResult;
import de.hybris.platform.cronjob.enums.CronJobStatus;
import de.hybris.platform.orderprocessing.model.OrderProcessModel;
import de.hybris.platform.processengine.BusinessProcessService;
import de.hybris.platform.servicelayer.cronjob.AbstractJobPerformable;
import de.hybris.platform.servicelayer.cronjob.PerformResult;
import de.hybris.platform.servicelayer.model.ModelService;
import de.hybris.platform.servicelayer.search.FlexibleSearchQuery;
import de.hybris.platform.servicelayer.search.FlexibleSearchService;
import de.hybris.training.core.jalo.OrderProcessTriggerCronJob;
import de.hybris.training.core.model.OrderProcessTriggerCronJobModel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Date;
import java.util.List;


public class OrderProcessTriggerJobPerformable extends AbstractJobPerformable<OrderProcessTriggerCronJobModel>
{

        private static final Logger LOG = LoggerFactory.getLogger(OrderProcessTriggerJobPerformable.class);

        private FlexibleSearchService flexibleSearchService;
        private BusinessProcessService businessProcessService;
        private ModelService modelService;

    public OrderProcessTriggerJobPerformable(FlexibleSearchService flexibleSearchService,BusinessProcessService businessProcessService,ModelService modelService) {
        this.flexibleSearchService = flexibleSearchService;
        this.businessProcessService = businessProcessService;
        this.modelService = modelService;
    }

    @Override
        public PerformResult perform(final OrderProcessTriggerCronJobModel cronJob)
        {
            LOG.info("OrderProcessTriggerJob started");

            try
            {
                // 1. Fetch pending orders
                List<OrderModel> pendingOrders = fetchPendingOrders(cronJob);

                if (pendingOrders.isEmpty())
                {
                    LOG.info("No pending orders found");
                    return new PerformResult(CronJobResult.SUCCESS, CronJobStatus.FINISHED);
                }

                LOG.info("Found {} pending orders to process", pendingOrders.size());

                // Start business process for each order
                for (OrderModel order : pendingOrders)
                {
                    // Skip if already has a running process
                    if (hasActiveProcess(order))
                    {
                        LOG.warn("Order {} already has active process, skipping", order.getCode());
                        continue;
                    }

                    startBusinessProcess(order);

                    // Check if job was aborted
                    if (cronJob.getRequestAbort())
                    {
                        LOG.info("CronJob abort requested, stopping");
                        return new PerformResult(CronJobResult.SUCCESS, CronJobStatus.ABORTED);
                    }
                }

                return new PerformResult(CronJobResult.SUCCESS, CronJobStatus.FINISHED);
            }
            catch (Exception e)
            {
                LOG.error("OrderProcessTriggerJob failed", e);
                return new PerformResult(CronJobResult.FAILURE, CronJobStatus.FINISHED);
            }
        }

        // ── Fetch pending orders ──────────────────────────────────────────────

        private List<OrderModel> fetchPendingOrders(final OrderProcessTriggerCronJobModel cronJob)
        {
            int batchSize = cronJob.getBatchSize() != null ? cronJob.getBatchSize() : 10;
            Date fromDate = cronJob.getProcessFromDate();

            StringBuilder queryStr = new StringBuilder(
                    "SELECT {o:pk} FROM {Order AS o} " +
                            "WHERE {o:status} = ({{ " +
                            "   SELECT {os:pk} FROM {OrderStatus AS os} " +
                            "   WHERE {os:code} = 'CREATED' " +
                            "}})"
            );

            if (fromDate != null)
            {
                queryStr.append(" AND {o:creationtime} >= ?fromDate");
            }

            queryStr.append(" ORDER BY {o:creationtime} ASC");

            FlexibleSearchQuery fsq = new FlexibleSearchQuery(queryStr.toString());
            fsq.setCount(batchSize);

            if (fromDate != null)
            {
                fsq.addQueryParameter("fromDate", fromDate);
            }

            return flexibleSearchService.<OrderModel>search(fsq).getResult();
        }

        // ── Check if order already has an active process ──────────────────────

        public boolean hasActiveProcess(final OrderModel order)
        {
            final String query =
                    "SELECT {bp:pk} FROM {OrderProcess AS bp} " +
                            "WHERE {bp:order} = ?order " +
                            "AND {bp:state} = ({{ " +
                            "   SELECT {ps:pk} FROM {ProcessState AS ps} " +
                            "   WHERE {ps:code} = 'RUNNING' " +
                            "}})";

            FlexibleSearchQuery fsq = new FlexibleSearchQuery(query);
            fsq.addQueryParameter("order", order);

            return !flexibleSearchService.<OrderProcessModel>search(fsq).getResult().isEmpty();
        }


        // ── Start the business process
        private void startBusinessProcess(final OrderModel order)
        {
            try
            {
                OrderProcessModel process = businessProcessService.createProcess(
                        "simple-order-" + order.getCode() + "-" + System.currentTimeMillis(),
                        "simple-order-process"
                );

                process.setOrder(order);
                modelService.save(process);
                businessProcessService.startProcess(process);

                LOG.info("Started process for order: {}", order.getCode());
            }
            catch (Exception e)
            {
                LOG.error("Failed to start process for order: {}", order.getCode(), e);
            }
        }

        @Override
        public boolean isAbortable()
        {
            return true;
        }



    }




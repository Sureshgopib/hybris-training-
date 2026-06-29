package de.hybris.training.core.job;

import de.hybris.platform.cronjob.enums.CronJobResult;
import de.hybris.platform.cronjob.enums.CronJobStatus;
import de.hybris.platform.servicelayer.cronjob.AbstractJobPerformable;
import de.hybris.platform.servicelayer.cronjob.PerformResult;
import de.hybris.training.core.dto.AbandonedCartData;
import de.hybris.training.core.model.AbandonedCartJobModel;
import de.hybris.training.core.service.AbandonedCartService;
import org.apache.log4j.Logger;

import java.util.List;

public class AbandonedCartJobPerformable
        extends AbstractJobPerformable<AbandonedCartJobModel> {

    private static final Logger LOG = Logger.getLogger(AbandonedCartJobPerformable.class);

    private AbandonedCartService abandonedCartService;

    @Override
    public PerformResult perform(final AbandonedCartJobModel job) {
        LOG.info("[AbandonedCartJob] Cronjob triggered");
        LOG.info("[AbandonedCartJob] Job started: " + job.getCode());

        try {

            Thread.sleep(1000*60);
            // ── Read all 3 attributes from items.xml job model ──

            // abandonedDays — default 7 if not configured
            final int abandonedDays = job.getAbandonedDays() != null ? job.getAbandonedDays() : 7;

            // fromAddress — sender email (from items.xml attribute)
            final String fromAddress = job.getFromAddress();

            // toAddress — business team recipient (from items.xml attribute)
            final String toAddress = job.getToAddress();

            // ── Validate required email fields ──────────────────
            if (fromAddress == null || fromAddress.trim().isEmpty()) {
                LOG.error("[AbandonedCartJob] fromAddress is not set." + " Please configure it in Backoffice.");
                return new PerformResult(CronJobResult.FAILURE, CronJobStatus.FINISHED);
            }

            if (toAddress == null || toAddress.trim().isEmpty()) {
                LOG.error("[AbandonedCartJob] toAddress is not set." + " Please configure it in Backoffice.");
                return new PerformResult(CronJobResult.FAILURE, CronJobStatus.FINISHED);
            }

            // ── Log the config ──────────────────────────────────
            LOG.info("[AbandonedCartJob] abandonedDays : " + abandonedDays);
            LOG.info("[AbandonedCartJob] fromAddress   : " + fromAddress);
            LOG.info("[AbandonedCartJob] toAddress     : " + toAddress);
            LOG.info("[AbandonedCartJob] Looking for carts abandoned for > "
                    + abandonedDays + " days");

            // ── Step 1: Find abandoned carts ────────────────────
            // Service → DAO → TypedQuery → List<CartModel>
            // → converts to List<AbandonedCartData>
            final List<AbandonedCartData> abandonedCarts = abandonedCartService.findAbandonedCarts(abandonedDays);

            LOG.info("[AbandonedCartJob] Found "
                    + abandonedCarts.size() + " abandoned carts");

            // ── Step 2: Skip email if no carts found ────────────
//            if (abandonedCarts.isEmpty()) {
//                LOG.info("[AbandonedCartJob] No abandoned carts found."
//                        + " No email will be sent.");
//                return new PerformResult(
//                        CronJobResult.SUCCESS, CronJobStatus.FINISHED);
//            }

            // ── Log each cart for audit trail ───────────────────
            for (final AbandonedCartData cart : abandonedCarts) {
                LOG.info("[AbandonedCartJob] Abandoned cart: "
                        + cart.getCartCode()
                        + " | Customer: " + cart.getCustomerEmail()
                        + " | Total: "    + cart.getTotalPrice()
                        + " | Days: "     + cart.getDaysSinceModified());
            }





            // ── Step 3: Send report to business team ────────────
            // Passes fromAddress + toAddress from items.xml attributes
            abandonedCartService.sendReportToBusinessTeam(
                    abandonedCarts,
                    fromAddress,    // ← job.getFromAddress()
                    toAddress,      // ← job.getToAddress()
                    abandonedDays);

            LOG.info("[AbandonedCartJob] Report sent successfully" + " to: " + toAddress);
            LOG.info("[AbandonedCartJob] ════ Job completed ════");

            return new PerformResult(
                    CronJobResult.SUCCESS, CronJobStatus.FINISHED);

        } catch (final Exception e) {
            LOG.error("[AbandonedCartJob] Job failed: " + e.getMessage(), e);
            return new PerformResult(CronJobResult.ERROR, CronJobStatus.FINISHED);
        }
    }

    // ── Spring XML setter ────────────────────────────────────
    public void setAbandonedCartService(final AbandonedCartService abandonedCartService) {
        this.abandonedCartService = abandonedCartService;
    }
    }

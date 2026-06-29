package de.hybris.training.fulfilmentprocess.actions.consignment;

import de.hybris.platform.ordersplitting.model.ConsignmentModel;
import de.hybris.platform.ordersplitting.model.ConsignmentProcessModel;
import de.hybris.platform.processengine.action.AbstractSimpleDecisionAction;
import de.hybris.platform.servicelayer.model.ModelService;
import de.hybris.training.fulfilmentprocess.service.CustomerEmailService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class SendShipmentNotificationAction  extends AbstractSimpleDecisionAction<ConsignmentProcessModel>{


        private static final Logger LOG = LoggerFactory.getLogger(SendShipmentNotificationAction.class);

        /**
         * Injected via setter by Spring XML.
         * Service that sends the notification email to the customer.
         * Implement this interface in your extension.
         */
        private CustomerEmailService customerEmailService;

        /**
         * Injected via setter by Spring XML.
         * Used to save state changes on the consignment model.
         */
        private ModelService modelService;

        /**
         * Called by the process engine the moment the wait node is unblocked.
         */
        @Override
        public Transition executeAction(final ConsignmentProcessModel process)
        {
            final ConsignmentModel consignment = process.getConsignment();

            LOG.info("[{}] sendShipmentNotificationAction started. "
                            + "Process resumed from waitForCarrierConfirmation. | processCode={}",
                    consignment.getCode(), process.getCode());

            // ── Read data saved by the listener before triggerEvent() ─────
            //
            // The listener called (in this exact order before calling triggerEvent):
            //   process.setCarrierStatus(carrierStatus)
            //   process.setTrackingNumber(trackingNumber)
            //   modelService.save(process)
            //   businessProcessService.triggerEvent(eventName)  ← leads here
            //
            final String carrierStatus  = process.getCarrierStatus();
            final String trackingNumber = process.getTrackingNumber();

            LOG.info("[{}] Values from process model | carrierStatus={} | trackingNumber={}",
                    consignment.getCode(), carrierStatus, trackingNumber);

            // ── Guard: check for null — listener must save before triggerEvent ──
            if (carrierStatus == null)
            {
                LOG.error("[{}] carrierStatus is null on the process model. "
                                + "The listener must call modelService.save(process) "
                                + "BEFORE calling businessProcessService.triggerEvent(). "
                                + "Returning NOK.",
                        consignment.getCode());
                return Transition.NOK;
            }

            // ── If carrier rejected the shipment, stop here ───────────────
            if ("REJECTED".equalsIgnoreCase(carrierStatus))
            {
                LOG.warn("[{}] Carrier rejected the shipment. "
                                + "No notification will be sent. Returning NOK.",
                        consignment.getCode());
                return Transition.NOK;
            }

            // ── Carrier confirmed — send the notification email ───────────
            final String customerEmail = consignment.getOrder().getUser().getUid();
            final String orderCode     = consignment.getOrder().getCode();
            final String carrierCode   = consignment.getCode();

            LOG.info("[{}] Sending shipment notification | to={} | carrier={} | tracking={}",
                    consignment.getCode(), customerEmail, carrierCode, trackingNumber);

            try
            {
                customerEmailService.sendShipmentNotification(
                        customerEmail,
                        orderCode,
                        carrierCode,
                        trackingNumber
                );

                LOG.info("[{}] Notification email sent successfully to {}.",
                        consignment.getCode(), customerEmail);

                return Transition.OK;
            }
            catch (final Exception ex)
            {
                LOG.error("[{}] Failed to send notification email to {}.",
                        consignment.getCode(), customerEmail, ex);
                return Transition.NOK;
            }
        }

        // ── Setters — Spring XML calls these to inject dependencies ──────

        public void setCustomerEmailService(final CustomerEmailService customerEmailService)
        {
            this.customerEmailService = customerEmailService;
        }

        public void setModelService(final ModelService modelService)
        {
            this.modelService = modelService;
        }
    }



package de.hybris.training.fulfilmentprocess.actions.order;

import com.training.facades.FraudCheckResponse;
import de.hybris.platform.core.enums.OrderStatus;
import de.hybris.platform.core.model.order.OrderModel;
import de.hybris.platform.orderprocessing.model.OrderProcessModel;
import de.hybris.platform.processengine.action.AbstractSimpleDecisionAction;
import de.hybris.platform.servicelayer.model.ModelService;
import de.hybris.platform.task.RetryLaterException;
import de.hybris.training.fulfilmentprocess.service.FraudCheckService;
import de.hybris.training.fulfilmentprocess.service.JwtTokenManager;
import org.apache.log4j.Logger;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.HttpClientErrorException;


public class FraudCheckAction extends AbstractSimpleDecisionAction<OrderProcessModel> {


    private static final Logger LOG = Logger.getLogger(FraudCheckAction.class);

    private FraudCheckService  fraudcheckservice;
    private ModelService modelservice;

    private JwtTokenManager jwtTokenManager;

    public JwtTokenManager getJwtTokenManager() {
        return jwtTokenManager;
    }

    public void setJwtTokenManager(JwtTokenManager jwtTokenManager) {
        this.jwtTokenManager = jwtTokenManager;
    }

    public ModelService getModelservice() {
        return modelservice;
    }

    public void setModelservice(ModelService modelservice) {
        this.modelservice = modelservice;
    }

    public FraudCheckService getFraudcheckservice() {
        return fraudcheckservice;
    }

    public void setFraudcheckservice(FraudCheckService fraudcheckservice) {
        this.fraudcheckservice = fraudcheckservice;
    }

    @Override
    public Transition executeAction(OrderProcessModel orderProcessModel) throws RetryLaterException, Exception {

        OrderModel order = orderProcessModel.getOrder();

        LOG.info("[FraudCheckAction] Starting fraud check for order: " + order.getCode());


        try {
            // ── Step 1: Get valid JWT token ───────────────────
            // Returns cached token if still valid,
            // or fetches a fresh one by logging into Spring Boot
            final String token = jwtTokenManager.getValidToken();

            // ── Step 2: Call fraud check API with JWT ─────────
            ResponseEntity<FraudCheckResponse> response = fraudcheckservice.fraudCheck(order, token);

            // ── Step 3: Process the response ──────────────────
            return processResponse(order, response);

        } catch (HttpClientErrorException.Unauthorized e) {
            // ── Step 4: Handle 401 — token rejected ───────────
            // Invalidate cache and retry ONCE with a fresh token
            LOG.warn("[FraudCheckAction] 401 Unauthorized received."
                    + " Refreshing token and retrying for order: "
                    + order.getCode());

            jwtTokenManager.invalidate();

            final String freshToken = jwtTokenManager.getValidToken();

            ResponseEntity<FraudCheckResponse> retryResponse = fraudcheckservice.fraudCheck(order, freshToken);

            return processResponse(order, retryResponse);

        } catch (Exception e) {
            LOG.error("[FraudCheckAction] Fraud check failed for order: "
                    + order.getCode() + " | " + e.getMessage(), e);
            throw e;
        }
    }


        private Transition processResponse(final OrderModel order,
        final ResponseEntity<FraudCheckResponse> response) {

            final FraudCheckResponse fraudCheckResponse = response.getBody();

            if (fraudCheckResponse.getRiskScore() > 90) {
                LOG.warn("[FraudCheckAction] FRAUD detected for order: "
                        + order.getCode()
                        + " | riskScore: " + fraudCheckResponse.getRiskScore());

                order.setFraudulent(true);
                order.setPotentiallyFraudulent(false);
                order.setStatus(OrderStatus.FRAUD_CHECKED);
                modelservice.save(order);
                return Transition.NOK;
            }

            LOG.info("[FraudCheckAction] Order cleared: "
                    + order.getCode()
                    + " | riskScore: " + fraudCheckResponse.getRiskScore());

            order.setFraudulent(false);
            order.setPotentiallyFraudulent(false);
            order.setStatus(OrderStatus.FRAUD_CHECKED);
            modelservice.save(order);
            return Transition.OK;
        }

//        ResponseEntity<FraudCheckResponse> response= fraudcheckservice.fraudCheck(order);
//
//        FraudCheckResponse fraudCheckResponse=response.getBody();
//
//        if(fraudCheckResponse.getRiskScore()>90)
//        {
//            order.setFraudulent(true);
//            order.setPotentiallyFraudulent(false);
//            order.setStatus(OrderStatus.FRAUD_CHECKED);
//            modelservice.save(order);
//            return Transition.NOK;
//        }
//
//        order.setFraudulent(false);
//        order.setPotentiallyFraudulent(false);
//        order.setStatus(OrderStatus.FRAUD_CHECKED);
//
//        modelservice.save(order);
//        return  Transition.OK;


    }




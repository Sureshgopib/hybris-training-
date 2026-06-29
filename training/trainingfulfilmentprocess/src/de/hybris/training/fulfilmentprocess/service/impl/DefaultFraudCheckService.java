package de.hybris.training.fulfilmentprocess.service.impl;

import com.training.facades.FraudCheckRequest;
import com.training.facades.FraudCheckResponse;
import de.hybris.platform.core.model.order.AbstractOrderModel;
import de.hybris.platform.servicelayer.dto.converter.Converter;
import de.hybris.training.fulfilmentprocess.service.FraudCheckService;
import org.apache.log4j.Logger;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;

public class DefaultFraudCheckService implements FraudCheckService {

    private static final Logger LOG = Logger.getLogger(DefaultFraudCheckService.class);

    // ── Injected via Spring XML ───────────────────────────────
    private Converter<AbstractOrderModel, FraudCheckRequest> fraudcheckrequestconverter;
    private RestTemplate restTemplate;   // injected — not created per call
    private String       fraudCheckUrl;  // injected from project.properties


    /**
     * Calls Spring Boot fraud check API with the JWT token
     * that was already obtained by FraudCheckAction.
     *
     * NOTE: token is passed IN from FraudCheckAction.
     *       Do NOT call jwtTokenManager.getValidToken() here again —
     *       that is FraudCheckAction's responsibility.
     *       The 401 retry + token refresh is also handled in FraudCheckAction.
     */
    @Override
    public ResponseEntity<FraudCheckResponse> fraudCheck(final AbstractOrderModel orderModel, final String token) {

        LOG.info("[DefaultFraudCheckService] Calling fraud check API" + " | url: " + fraudCheckUrl);

        // Step 1: Convert OrderModel → FraudCheckRequest using your converter
        final FraudCheckRequest requestBody = fraudcheckrequestconverter.convert(orderModel);

        // Step 2: Build HTTP headers with the JWT token passed from Action
        final HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(token);
        // ↑ sets: Authorization: Bearer eyJhbGci...

        // Step 3: Wrap body + headers
        final HttpEntity<FraudCheckRequest> request = new HttpEntity<>(requestBody, headers);

        // Step 4: POST to Spring Boot and return response
        // 401 handling is done in FraudCheckAction — not here
        final ResponseEntity<FraudCheckResponse> response = restTemplate.postForEntity(fraudCheckUrl, request, FraudCheckResponse.class);

        LOG.info("[DefaultFraudCheckService] Response status: " + response.getStatusCode());

        return response;
    }

    private FraudCheckRequest buildRequest(final AbstractOrderModel order) {
        FraudCheckRequest req = new FraudCheckRequest();
        req.setOrderCode(order.getCode());              // ← setOrderCode not setOrderId
        req.setCustomerid(Integer.valueOf(order.getUser().getUid()));
        req.setTotalPrice(order.getTotalPrice() != null ? order.getTotalPrice() : 0.0);         // ← setTotalPrice not setAmount
        req.setCurrency(order.getCurrency() != null ? order.getCurrency().getIsocode() : "USD");
        if (order.getDeliveryAddress() != null && order.getDeliveryAddress().getCountry() != null) {
            req.setCountry(order.getDeliveryAddress().getCountry().getIsocode());
        }
        return req;
    }



    public Converter<AbstractOrderModel, FraudCheckRequest> getFraudcheckrequestconverter() {
        return fraudcheckrequestconverter;
    }

    public void setFraudcheckrequestconverter(
            final Converter<AbstractOrderModel, FraudCheckRequest> fraudcheckrequestconverter) {
        this.fraudcheckrequestconverter = fraudcheckrequestconverter;
    }

    public RestTemplate getRestTemplate() {
        return restTemplate;
    }

    public void setRestTemplate(final RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public String getFraudCheckUrl() {
        return fraudCheckUrl;
    }

    public void setFraudCheckUrl(final String fraudCheckUrl) {
        this.fraudCheckUrl = fraudCheckUrl;
    }
}


















































//
//    public JwtTokenManager getJwtTokenManager() {
//        return jwtTokenManager;
//    }
//
//    public void setJwtTokenManager(JwtTokenManager jwtTokenManager) {
//        this.jwtTokenManager = jwtTokenManager;
//    }
//
//    private JwtTokenManager jwtTokenManager;
//
//    private Converter<AbstractOrderModel, FraudCheckRequest> fraudcheckrequestconverter;
//
//    public Converter<AbstractOrderModel, FraudCheckRequest> getFraudcheckrequestconverter() {
//        return fraudcheckrequestconverter;
//    }
//
//    public void setFraudcheckrequestconverter(Converter<AbstractOrderModel, FraudCheckRequest> fraudcheckrequestconverter) {
//        this.fraudcheckrequestconverter = fraudcheckrequestconverter;
//    }
//
//
//
//    @Override
//    public ResponseEntity<FraudCheckResponse> fraudCheck(AbstractOrderModel orderModel,String token) {
//
//        FraudCheckRequest requestBody=fraudcheckrequestconverter.convert(orderModel);
//
//
//        RestTemplate restTemplate = new RestTemplate();
//        String url = "http://localhost:8080/api/fraudCheck";
//
//        token = jwtTokenManager.getValidToken();
//        HttpHeaders headers = new HttpHeaders();
//        headers.setContentType(MediaType.APPLICATION_JSON);
//        headers.setBearerAuth(token);
//
//        HttpEntity<FraudCheckRequest> request = new HttpEntity<>(requestBody, headers);
//        ResponseEntity<FraudCheckResponse> response = null;
//        try {
//            response = restTemplate.postForEntity(url, request, FraudCheckResponse.class);
//
//        }
//        catch (HttpClientErrorException.Unauthorized e)
//        {
//            jwtTokenManager.invalidate();
//            token=jwtTokenManager.getValidToken();
//            headers.setBearerAuth(token);
//            request = new HttpEntity<>(requestBody, headers);
//            response=restTemplate.postForEntity(url,request,FraudCheckResponse.class);
//        }
//        return response;
//    }
//}

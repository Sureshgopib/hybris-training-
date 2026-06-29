package de.hybris.training.fulfilmentprocess.service;

public interface CustomerEmailService {

    void sendShipmentNotification(
            String customerEmail,
            String orderCode,
            String carrierCode,
            String trackingNumber);
}

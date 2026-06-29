package de.hybris.training.facades.populators;

import com.training.facades.FraudCheckRequest;
import de.hybris.platform.commercefacades.user.data.AddressData;
import de.hybris.platform.converters.Populator;
import de.hybris.platform.core.model.order.AbstractOrderModel;
import de.hybris.platform.core.model.order.OrderModel;
import de.hybris.platform.core.model.user.AddressModel;
import de.hybris.platform.servicelayer.dto.converter.ConversionException;
import de.hybris.platform.servicelayer.dto.converter.Converter;

public class FraudCheckRequestPopulator implements Populator<AbstractOrderModel, FraudCheckRequest> {
    private Converter<AddressModel, AddressData> addressConverter;
    @Override
    public void populate(AbstractOrderModel orderModel, FraudCheckRequest fraudCheckRequest) throws ConversionException {

        fraudCheckRequest.setBillingAddress(addressConverter.convert(orderModel.getPaymentAddress()));
        fraudCheckRequest.setShippingAddress(addressConverter.convert(orderModel.getDeliveryAddress()));
        fraudCheckRequest.setEmail(orderModel.getUser().getUid());
        fraudCheckRequest.setOrderCount(orderModel.getUser().getOrders().size());
        fraudCheckRequest.setUid(orderModel.getUser().getUid());
        fraudCheckRequest.setTotalPrice(orderModel.getTotalPrice());
        fraudCheckRequest.setOrderCode(orderModel.getCode());
    }

    public Converter<AddressModel, AddressData> getAddressConverter() {
        return addressConverter;
    }

    public void setAddressConverter(Converter<AddressModel, AddressData> addressConverter) {
        this.addressConverter = addressConverter;
    }
}

package de.hybris.training.facades.populators;

import de.hybris.platform.commercefacades.user.data.CustomerData;
import de.hybris.platform.commercefacades.user.data.RegisterData;
import de.hybris.platform.converters.Populator;
import de.hybris.platform.core.model.user.CustomerModel;
import de.hybris.platform.servicelayer.dto.converter.ConversionException;


public class ReverseMobileNumberPopulator implements Populator<CustomerModel, CustomerData> {
    @Override
    public void populate(CustomerModel customerModel,CustomerData customerdata) throws ConversionException
    {

        if(customerModel.getMobileNumber() != null)
        {
            customerdata.setMobileNumber(customerModel.getMobileNumber());
        }

    }
}

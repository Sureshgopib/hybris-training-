package de.hybris.training.facades.converters;

import de.hybris.platform.commercefacades.user.data.CustomerData;
import de.hybris.platform.converters.Populator;
import de.hybris.platform.core.model.user.CustomerModel;
import de.hybris.platform.servicelayer.dto.converter.ConversionException;
import de.hybris.platform.servicelayer.dto.converter.Converter;

import java.util.List;

public class MobileNumberConverter implements Converter<CustomerModel, CustomerData> {
    List<Populator<CustomerModel,CustomerData>> populators;

    public List<Populator<CustomerModel, CustomerData>> getPopulators() {
        return populators;
    }

    public void setPopulators(List<Populator<CustomerModel, CustomerData>> populators) {
        this.populators = populators;
    }


    @Override
    public CustomerData convert(CustomerModel customerModel) throws ConversionException {
        CustomerData customerData = new CustomerData();
        return convert(customerModel, customerData);

    }

    @Override
    public CustomerData convert(CustomerModel customerModel, CustomerData customerData) throws ConversionException {
       if(populators!=null)
       {
           for(final Populator<CustomerModel,CustomerData> populator : populators)
           {
               populator.populate(customerModel,customerData);
           }
       }
       return customerData;
    }
}

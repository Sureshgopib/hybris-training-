package de.hybris.training.core.decorator;

import de.hybris.platform.impex.jalo.header.AbstractImpExCSVCellDecorator;

import java.util.Map;
import java.util.Objects;

public class PhoneNumberDecorator extends AbstractImpExCSVCellDecorator {

    public static final String  DIAL_CODE="+44";
    public static final String  COUNRT_CODE="GB";

    @Override
    public String decorate(int position, Map<Integer, String> srcLine) {

        String cellNumber = srcLine.get(Integer.valueOf(position));
        if (cellNumber == null || cellNumber.trim().isEmpty()){
            return cellNumber;
        }
        String countryCode=srcLine.get(Integer.valueOf(position-1));
        if (Objects.equals(countryCode, COUNRT_CODE)){
            return DIAL_CODE+" "+cellNumber;
        }
        return cellNumber;
    }
}


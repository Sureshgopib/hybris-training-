package de.hybris.training.storefront.forms.validation;

import de.hybris.platform.cmsfacades.common.function.Validator;
import de.hybris.training.storefront.forms.NewRegisterForm;
import org.springframework.stereotype.Component;
import org.springframework.validation.Errors;
import org.springframework.validation.ValidationUtils;

@Component("newRegisterValidator")
public class NewRegisterFormValidation implements Validator<NewRegisterForm> {



    public void validate(Object target, Errors errors) {
        NewRegisterForm form = (NewRegisterForm) target;

        // Required fields
        ValidationUtils.rejectIfEmptyOrWhitespace(errors, "firstName", "field.required", "First Name is required");
        ValidationUtils.rejectIfEmptyOrWhitespace(errors, "lastName", "field.required", "Last Name is required");
        ValidationUtils.rejectIfEmptyOrWhitespace(errors, "email", "field.required", "Email is required");
        ValidationUtils.rejectIfEmptyOrWhitespace(errors, "pwd", "field.required", "Password is required");
        ValidationUtils.rejectIfEmptyOrWhitespace(errors, "checkPwd", "field.required", "Confirm Password is required");
        ValidationUtils.rejectIfEmptyOrWhitespace(errors, "mobileNumber", "field.required", "Mobile number is required");

        // Password match
        if (form.getPwd() != null && form.getCheckPwd() != null && !form.getPwd().equals(form.getCheckPwd())) {
            errors.rejectValue("checkPwd", "register.pwd.mismatch", "Passwords do not match");
        }

        // Mobile number format (example: 10 digits)
        if (form.getMobileNumber() != null && !form.getMobileNumber().matches("\\d{10}")) {
            errors.rejectValue("mobileNumber", "field.format", "Mobile number must be 10 digits");
        }

        // Terms check
        if (!form.isTermsCheck()) {
            errors.rejectValue("termsCheck", "register.terms.not.accepted", "You must accept the terms and conditions");
        }


    }


    @Override
    public void validate(NewRegisterForm validatee) {

    }
}

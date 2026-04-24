package com.system.customerservice.domain.validation;

import com.system.customerservice.domain.port.out.ProductServicePort;
import com.system.customerservice.domain.validation.rules.ActiveStatusValidationRule;
import com.system.customerservice.domain.validation.rules.AgeValidationRule;
import com.system.customerservice.domain.validation.rules.EmailFormatValidationRule;
import com.system.customerservice.domain.validation.rules.LinkedProductsValidationRule;
import com.system.customerservice.domain.validation.rules.NameLengthValidationRule;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CustomerValidationChain {
    private final ProductServicePort productServicePort;

    public BusinessRule buildCreateChain() {
        return buildCommonChain();
    }

    public BusinessRule buildUpdateChain() {
        return buildCommonChain();
    }

    public BusinessRule buildInactivateChain() {
        BusinessRule activeStatus = new ActiveStatusValidationRule();
        BusinessRule linkedProducts = new LinkedProductsValidationRule(productServicePort);
        
        activeStatus.setNext(linkedProducts);
        return activeStatus;
    }

    private BusinessRule buildCommonChain() {
        BusinessRule age = new AgeValidationRule();
        BusinessRule email = new EmailFormatValidationRule();
        BusinessRule name = new NameLengthValidationRule();

        age.setNext(email);
        email.setNext(name);
        return age;
    }
}

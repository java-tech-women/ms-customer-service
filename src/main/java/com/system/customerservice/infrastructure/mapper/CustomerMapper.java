package com.system.customerservice.infrastructure.mapper;

import com.system.customerservice.domain.model.Customer;
import com.system.customerservice.infrastructure.adapter.out.persistence.entity.CustomerEntity;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface CustomerMapper {
    Customer toDomain(CustomerEntity entity);
    CustomerEntity toEntity(Customer domain);
}

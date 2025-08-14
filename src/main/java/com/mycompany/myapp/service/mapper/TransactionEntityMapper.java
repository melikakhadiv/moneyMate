package com.mycompany.myapp.service.mapper;

import com.mycompany.myapp.domain.AccountEntity;
import com.mycompany.myapp.domain.CategoryEntity;
import com.mycompany.myapp.domain.TransactionEntity;
import com.mycompany.myapp.service.dto.AccountEntityDTO;
import com.mycompany.myapp.service.dto.CategoryEntityDTO;
import com.mycompany.myapp.service.dto.TransactionEntityDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link TransactionEntity} and its DTO {@link TransactionEntityDTO}.
 */
@Mapper(componentModel = "spring")
public interface TransactionEntityMapper extends EntityMapper<TransactionEntityDTO, TransactionEntity> {
    @Mapping(target = "account", source = "account", qualifiedByName = "accountEntityName")
    @Mapping(target = "category", source = "category", qualifiedByName = "categoryEntityName")
    TransactionEntityDTO toDto(TransactionEntity s);

    @Named("accountEntityName")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "name", source = "name")
    AccountEntityDTO toDtoAccountEntityName(AccountEntity accountEntity);

    @Named("categoryEntityName")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "name", source = "name")
    CategoryEntityDTO toDtoCategoryEntityName(CategoryEntity categoryEntity);
}

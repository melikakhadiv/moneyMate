package com.mycompany.myapp.service.mapper;

import com.mycompany.myapp.domain.AccountEntity;
import com.mycompany.myapp.service.dto.AccountEntityDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link AccountEntity} and its DTO {@link AccountEntityDTO}.
 */
@Mapper(componentModel = "spring")
public interface AccountEntityMapper extends EntityMapper<AccountEntityDTO, AccountEntity> {}

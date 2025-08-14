package com.mycompany.myapp.service.mapper;

import com.mycompany.myapp.domain.CategoryEntity;
import com.mycompany.myapp.service.dto.CategoryEntityDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link CategoryEntity} and its DTO {@link CategoryEntityDTO}.
 */
@Mapper(componentModel = "spring")
public interface CategoryEntityMapper extends EntityMapper<CategoryEntityDTO, CategoryEntity> {}

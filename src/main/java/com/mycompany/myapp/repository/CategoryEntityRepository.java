package com.mycompany.myapp.repository;

import com.mycompany.myapp.domain.CategoryEntity;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the CategoryEntity entity.
 */
@SuppressWarnings("unused")
@Repository
public interface CategoryEntityRepository extends JpaRepository<CategoryEntity, Long>, JpaSpecificationExecutor<CategoryEntity> {}

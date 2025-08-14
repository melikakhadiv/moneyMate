package com.mycompany.myapp.repository;

import com.mycompany.myapp.domain.TransactionEntity;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the TransactionEntity entity.
 */
@Repository
public interface TransactionEntityRepository extends JpaRepository<TransactionEntity, Long>, JpaSpecificationExecutor<TransactionEntity> {
    default Optional<TransactionEntity> findOneWithEagerRelationships(Long id) {
        return this.findOneWithToOneRelationships(id);
    }

    default List<TransactionEntity> findAllWithEagerRelationships() {
        return this.findAllWithToOneRelationships();
    }

    default Page<TransactionEntity> findAllWithEagerRelationships(Pageable pageable) {
        return this.findAllWithToOneRelationships(pageable);
    }

    @Query(
        value = "select transactionEntity from TransactionEntity transactionEntity left join fetch transactionEntity.account left join fetch transactionEntity.category",
        countQuery = "select count(transactionEntity) from TransactionEntity transactionEntity"
    )
    Page<TransactionEntity> findAllWithToOneRelationships(Pageable pageable);

    @Query(
        "select transactionEntity from TransactionEntity transactionEntity left join fetch transactionEntity.account left join fetch transactionEntity.category"
    )
    List<TransactionEntity> findAllWithToOneRelationships();

    @Query(
        "select transactionEntity from TransactionEntity transactionEntity left join fetch transactionEntity.account left join fetch transactionEntity.category where transactionEntity.id =:id"
    )
    Optional<TransactionEntity> findOneWithToOneRelationships(@Param("id") Long id);
}

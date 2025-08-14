package com.mycompany.myapp.service.impl;

import com.mycompany.myapp.domain.TransactionEntity;
import com.mycompany.myapp.repository.TransactionEntityRepository;
import com.mycompany.myapp.service.TransactionEntityService;
import com.mycompany.myapp.service.dto.TransactionEntityDTO;
import com.mycompany.myapp.service.mapper.TransactionEntityMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.mycompany.myapp.domain.TransactionEntity}.
 */
@Service
@Transactional
public class TransactionEntityServiceImpl implements TransactionEntityService {

    private static final Logger LOG = LoggerFactory.getLogger(TransactionEntityServiceImpl.class);

    private final TransactionEntityRepository transactionEntityRepository;

    private final TransactionEntityMapper transactionEntityMapper;

    public TransactionEntityServiceImpl(
        TransactionEntityRepository transactionEntityRepository,
        TransactionEntityMapper transactionEntityMapper
    ) {
        this.transactionEntityRepository = transactionEntityRepository;
        this.transactionEntityMapper = transactionEntityMapper;
    }

    @Override
    public TransactionEntityDTO save(TransactionEntityDTO transactionEntityDTO) {
        LOG.debug("Request to save TransactionEntity : {}", transactionEntityDTO);
        TransactionEntity transactionEntity = transactionEntityMapper.toEntity(transactionEntityDTO);
        transactionEntity = transactionEntityRepository.save(transactionEntity);
        return transactionEntityMapper.toDto(transactionEntity);
    }

    @Override
    public TransactionEntityDTO update(TransactionEntityDTO transactionEntityDTO) {
        LOG.debug("Request to update TransactionEntity : {}", transactionEntityDTO);
        TransactionEntity transactionEntity = transactionEntityMapper.toEntity(transactionEntityDTO);
        transactionEntity = transactionEntityRepository.save(transactionEntity);
        return transactionEntityMapper.toDto(transactionEntity);
    }

    @Override
    public Optional<TransactionEntityDTO> partialUpdate(TransactionEntityDTO transactionEntityDTO) {
        LOG.debug("Request to partially update TransactionEntity : {}", transactionEntityDTO);

        return transactionEntityRepository
            .findById(transactionEntityDTO.getId())
            .map(existingTransactionEntity -> {
                transactionEntityMapper.partialUpdate(existingTransactionEntity, transactionEntityDTO);

                return existingTransactionEntity;
            })
            .map(transactionEntityRepository::save)
            .map(transactionEntityMapper::toDto);
    }

    public Page<TransactionEntityDTO> findAllWithEagerRelationships(Pageable pageable) {
        return transactionEntityRepository.findAllWithEagerRelationships(pageable).map(transactionEntityMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<TransactionEntityDTO> findOne(Long id) {
        LOG.debug("Request to get TransactionEntity : {}", id);
        return transactionEntityRepository.findOneWithEagerRelationships(id).map(transactionEntityMapper::toDto);
    }

    @Override
    public void delete(Long id) {
        LOG.debug("Request to delete TransactionEntity : {}", id);
        transactionEntityRepository.deleteById(id);
    }
}

package com.mycompany.myapp.service.impl;

import com.mycompany.myapp.domain.AccountEntity;
import com.mycompany.myapp.repository.AccountEntityRepository;
import com.mycompany.myapp.service.AccountEntityService;
import com.mycompany.myapp.service.dto.AccountEntityDTO;
import com.mycompany.myapp.service.mapper.AccountEntityMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.mycompany.myapp.domain.AccountEntity}.
 */
@Service
@Transactional
public class AccountEntityServiceImpl implements AccountEntityService {

    private static final Logger LOG = LoggerFactory.getLogger(AccountEntityServiceImpl.class);

    private final AccountEntityRepository accountEntityRepository;

    private final AccountEntityMapper accountEntityMapper;

    public AccountEntityServiceImpl(AccountEntityRepository accountEntityRepository, AccountEntityMapper accountEntityMapper) {
        this.accountEntityRepository = accountEntityRepository;
        this.accountEntityMapper = accountEntityMapper;
    }

    @Override
    public AccountEntityDTO save(AccountEntityDTO accountEntityDTO) {
        LOG.debug("Request to save AccountEntity : {}", accountEntityDTO);
        AccountEntity accountEntity = accountEntityMapper.toEntity(accountEntityDTO);
        accountEntity = accountEntityRepository.save(accountEntity);
        return accountEntityMapper.toDto(accountEntity);
    }

    @Override
    public AccountEntityDTO update(AccountEntityDTO accountEntityDTO) {
        LOG.debug("Request to update AccountEntity : {}", accountEntityDTO);
        AccountEntity accountEntity = accountEntityMapper.toEntity(accountEntityDTO);
        accountEntity = accountEntityRepository.save(accountEntity);
        return accountEntityMapper.toDto(accountEntity);
    }

    @Override
    public Optional<AccountEntityDTO> partialUpdate(AccountEntityDTO accountEntityDTO) {
        LOG.debug("Request to partially update AccountEntity : {}", accountEntityDTO);

        return accountEntityRepository
            .findById(accountEntityDTO.getId())
            .map(existingAccountEntity -> {
                accountEntityMapper.partialUpdate(existingAccountEntity, accountEntityDTO);

                return existingAccountEntity;
            })
            .map(accountEntityRepository::save)
            .map(accountEntityMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<AccountEntityDTO> findOne(Long id) {
        LOG.debug("Request to get AccountEntity : {}", id);
        return accountEntityRepository.findById(id).map(accountEntityMapper::toDto);
    }

    @Override
    public void delete(Long id) {
        LOG.debug("Request to delete AccountEntity : {}", id);
        accountEntityRepository.deleteById(id);
    }
}

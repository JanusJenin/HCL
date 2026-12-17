package com.janus.exam.user.service;

import com.janus.exam.common.exception.BadRequestException;
import com.janus.exam.common.exception.DuplicateResourceException;
import com.janus.exam.common.exception.ResourceNotFoundException;
import com.janus.exam.user.dto.BatchRequest;
import com.janus.exam.user.dto.BatchResponse;
import com.janus.exam.user.dto.PagedResponse;
import com.janus.exam.user.dto.PublicBatchOptionDto;
import com.janus.exam.user.entity.Batch;
import com.janus.exam.user.repository.BatchRepository;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implements batch creation, updates, and paginated queries.
 */
@Service
public class BatchServiceImpl implements BatchService {

    private final BatchRepository batchRepository;

    public BatchServiceImpl(BatchRepository batchRepository) {
        this.batchRepository = batchRepository;
    }

    @Override
    @Transactional
    public BatchResponse createBatch(BatchRequest request) {
        String normalizedCode = request.code().trim().toUpperCase();
        if (batchRepository.existsByCodeIgnoreCase(normalizedCode)) {
            throw new DuplicateResourceException("Batch already exists with code: " + normalizedCode);
        }

        Batch batch = new Batch();
        batch.setCode(normalizedCode);
        batch.setName(request.name().trim());
        batch.setDepartment(request.department().trim());
        batch.setAcademicYear(request.academicYear().trim());
        batch.setActive(request.active() == null || request.active());

        return toResponse(batchRepository.save(batch));
    }

    @Override
    @Transactional
    public BatchResponse updateBatch(Long batchId, BatchRequest request) {
        Batch batch = batchRepository.findById(batchId)
                .orElseThrow(() -> new ResourceNotFoundException("Batch not found: " + batchId));

        String normalizedCode = request.code().trim().toUpperCase();
        if (!batch.getCode().equalsIgnoreCase(normalizedCode)
                && batchRepository.existsByCodeIgnoreCase(normalizedCode)) {
            throw new DuplicateResourceException("Batch code already in use: " + normalizedCode);
        }

        batch.setCode(normalizedCode);
        batch.setName(request.name().trim());
        batch.setDepartment(request.department().trim());
        batch.setAcademicYear(request.academicYear().trim());
        if (request.active() != null) {
            batch.setActive(request.active());
        }

        return toResponse(batchRepository.save(batch));
    }

    @Override
    @Transactional(readOnly = true)
    public BatchResponse getBatchById(Long batchId) {
        Batch batch = batchRepository.findById(batchId)
                .orElseThrow(() -> new ResourceNotFoundException("Batch not found: " + batchId));
        return toResponse(batch);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<BatchResponse> listBatches(Boolean activeOnly, Pageable pageable) {
        if (pageable.getPageSize() > 100) {
            throw new BadRequestException("Page size must not exceed 100");
        }
        Page<Batch> page = Boolean.TRUE.equals(activeOnly)
                ? batchRepository.findByActiveTrue(pageable)
                : batchRepository.findAll(pageable);
        return PagedResponse.from(page.map(this::toResponse));
    }

    @Override
    @Transactional(readOnly = true)
    public List<PublicBatchOptionDto> listActiveBatchOptions() {
        return batchRepository.findByActiveTrueOrderByNameAscCodeAsc().stream()
                .map(b -> new PublicBatchOptionDto(
                        b.getId(),
                        b.getCode(),
                        b.getName(),
                        b.getDepartment(),
                        b.getAcademicYear()
                ))
                .toList();
    }

    private BatchResponse toResponse(Batch batch) {
        return new BatchResponse(
                batch.getId(),
                batch.getCode(),
                batch.getName(),
                batch.getDepartment(),
                batch.getAcademicYear(),
                batch.isActive(),
                batch.getCreatedAt()
        );
    }
}

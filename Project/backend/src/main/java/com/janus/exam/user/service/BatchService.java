package com.janus.exam.user.service;

import com.janus.exam.user.dto.BatchRequest;
import com.janus.exam.user.dto.BatchResponse;
import com.janus.exam.user.dto.PagedResponse;
import com.janus.exam.user.dto.PublicBatchOptionDto;
import java.util.List;
import org.springframework.data.domain.Pageable;

/**
 * Service contract for academic batch management.
 */
public interface BatchService {

    BatchResponse createBatch(BatchRequest request);

    BatchResponse updateBatch(Long batchId, BatchRequest request);

    BatchResponse getBatchById(Long batchId);

    PagedResponse<BatchResponse> listBatches(Boolean activeOnly, Pageable pageable);

    List<PublicBatchOptionDto> listActiveBatchOptions();
}

package com.remotequeue.service;

import com.remotequeue.dto.request.CreateReviewRequest;
import com.remotequeue.dto.response.ReviewResponse;
import com.remotequeue.entity.Business;
import com.remotequeue.entity.QueueEntry;
import com.remotequeue.entity.Review;
import com.remotequeue.entity.User;
import com.remotequeue.enums.QueueEntryStatus;
import com.remotequeue.exception.BusinessException;
import com.remotequeue.exception.ResourceNotFoundException;
import com.remotequeue.repository.BusinessRepository;
import com.remotequeue.repository.QueueEntryRepository;
import com.remotequeue.repository.ReviewRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final QueueEntryRepository queueEntryRepository;
    private final BusinessRepository businessRepository;

    @Transactional
    public ReviewResponse createReview(Long customerId, CreateReviewRequest request) {
        QueueEntry entry = queueEntryRepository.findById(request.getQueueEntryId())
                .orElseThrow(() -> new ResourceNotFoundException("QueueEntry", "id", request.getQueueEntryId()));

        if (!entry.getCustomer().getId().equals(customerId)) {
            throw new BusinessException("You can only review your own queue entries", HttpStatus.FORBIDDEN);
        }

        if (entry.getStatus() != QueueEntryStatus.SERVED) {
            throw new BusinessException("You can only review after being served");
        }

        if (reviewRepository.existsByCustomerIdAndQueueEntryId(customerId, entry.getId())) {
            throw new BusinessException("You have already reviewed this visit", HttpStatus.CONFLICT);
        }

        Review review = Review.builder()
                .customer(User.builder().id(customerId).build())
                .business(entry.getBusiness())
                .queueEntry(entry)
                .rating(request.getRating())
                .comment(request.getComment())
                .build();

        review = reviewRepository.save(review);

        updateBusinessRating(entry.getBusiness().getId());

        review.setCustomer(entry.getCustomer());
        return ReviewResponse.from(review);
    }

    @Transactional(readOnly = true)
    public Page<ReviewResponse> getBusinessReviews(Long businessId, Pageable pageable) {
        return reviewRepository.findByBusinessIdOrderByCreatedAtDesc(businessId, pageable)
                .map(ReviewResponse::from);
    }

    private void updateBusinessRating(Long businessId) {
        Double avgRating = reviewRepository.getAverageRatingByBusinessId(businessId);
        int count = reviewRepository.countByBusinessId(businessId);

        Business business = businessRepository.findById(businessId)
                .orElseThrow(() -> new ResourceNotFoundException("Business", "id", businessId));
        business.setAverageRating(Math.round(avgRating * 10.0) / 10.0);
        business.setTotalReviews(count);
        businessRepository.save(business);
    }
}

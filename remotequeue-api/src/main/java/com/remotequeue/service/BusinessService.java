package com.remotequeue.service;

import com.remotequeue.dto.request.*;
import com.remotequeue.dto.response.*;
import com.remotequeue.entity.*;
import com.remotequeue.enums.BusinessType;
import com.remotequeue.enums.QueueEntryStatus;
import com.remotequeue.enums.UserRole;
import com.remotequeue.exception.BusinessException;
import com.remotequeue.exception.ResourceNotFoundException;
import com.remotequeue.redis.RedisQueueManager;
import com.remotequeue.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BusinessService {

    private final BusinessRepository businessRepository;
    private final CounterRepository counterRepository;
    private final StaffAssignmentRepository staffAssignmentRepository;
    private final UserRepository userRepository;
    private final QueueEntryRepository queueEntryRepository;
    private final RedisQueueManager queueManager;

    @Transactional
    public BusinessResponse createBusiness(Long ownerId, CreateBusinessRequest request) {
        User owner = userRepository.findById(ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", ownerId));

        if (owner.getRole() != UserRole.BUSINESS_OWNER) {
            throw new BusinessException("Only business owners can create businesses", HttpStatus.FORBIDDEN);
        }

        Business business = Business.builder()
                .owner(owner)
                .name(request.getName())
                .type(request.getType())
                .description(request.getDescription())
                .address(request.getAddress())
                .city(request.getCity())
                .latitude(request.getLatitude())
                .longitude(request.getLongitude())
                .phone(request.getPhone())
                .operatingHours(request.getOperatingHours())
                .imageUrl(request.getImageUrl())
                .build();

        business = businessRepository.save(business);
        return BusinessResponse.from(business, List.of());
    }

    @Transactional
    public BusinessResponse updateBusiness(Long ownerId, Long businessId, UpdateBusinessRequest request) {
        Business business = getOwnedBusiness(ownerId, businessId);

        if (request.getName() != null) business.setName(request.getName());
        if (request.getType() != null) business.setType(request.getType());
        if (request.getDescription() != null) business.setDescription(request.getDescription());
        if (request.getAddress() != null) business.setAddress(request.getAddress());
        if (request.getCity() != null) business.setCity(request.getCity());
        if (request.getLatitude() != null) business.setLatitude(request.getLatitude());
        if (request.getLongitude() != null) business.setLongitude(request.getLongitude());
        if (request.getPhone() != null) business.setPhone(request.getPhone());
        if (request.getOperatingHours() != null) business.setOperatingHours(request.getOperatingHours());
        if (request.getImageUrl() != null) business.setImageUrl(request.getImageUrl());
        if (request.getActive() != null) business.setActive(request.getActive());

        business = businessRepository.save(business);
        List<CounterResponse> counterResponses = getCounterResponses(business.getId());
        return BusinessResponse.from(business, counterResponses);
    }

    @Transactional(readOnly = true)
    public BusinessResponse getBusiness(Long businessId) {
        Business business = businessRepository.findByIdWithCounters(businessId)
                .orElseThrow(() -> new ResourceNotFoundException("Business", "id", businessId));
        List<CounterResponse> counterResponses = getCounterResponses(business.getId());
        return BusinessResponse.from(business, counterResponses);
    }

    @Transactional(readOnly = true)
    public Page<BusinessBrowseResponse> browseBusinesses(String city, BusinessType type, Pageable pageable) {
        Page<Business> businesses = businessRepository.findActiveBusinesses(city, type, pageable);
        return businesses.map(b -> {
            int queueCount = queueEntryRepository.countByBusinessIdAndStatus(b.getId(), QueueEntryStatus.WAITING);
            int eta = estimateWait(b.getId());
            return BusinessBrowseResponse.from(b, queueCount, eta);
        });
    }

    @Transactional(readOnly = true)
    public List<BusinessResponse> getMyBusinesses(Long ownerId) {
        return businessRepository.findByOwnerId(ownerId).stream()
                .map(b -> BusinessResponse.from(b, getCounterResponses(b.getId())))
                .toList();
    }

    @Transactional
    public CounterResponse addCounter(Long ownerId, Long businessId, CreateCounterRequest request) {
        Business business = getOwnedBusiness(ownerId, businessId);

        Counter counter = Counter.builder()
                .business(business)
                .name(request.getName())
                .avgServiceTimeMinutes(request.getAvgServiceTimeMinutes())
                .maxCapacity(request.getMaxCapacity())
                .build();

        counter = counterRepository.save(counter);
        return CounterResponse.from(counter, 0);
    }

    @Transactional
    public void inviteStaff(Long ownerId, Long businessId, InviteStaffRequest request) {
        getOwnedBusiness(ownerId, businessId);

        User staffUser = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new BusinessException("User not found with that email"));

        if (staffAssignmentRepository.existsByUserIdAndBusinessId(staffUser.getId(), businessId)) {
            throw new BusinessException("User is already assigned to this business");
        }

        Counter counter = null;
        if (request.getCounterId() != null) {
            counter = counterRepository.findById(request.getCounterId())
                    .orElseThrow(() -> new ResourceNotFoundException("Counter", "id", request.getCounterId()));
        }

        staffUser.setRole(UserRole.STAFF);
        userRepository.save(staffUser);

        StaffAssignment assignment = StaffAssignment.builder()
                .user(staffUser)
                .business(businessRepository.getReferenceById(businessId))
                .counter(counter)
                .role(request.getRole())
                .build();

        staffAssignmentRepository.save(assignment);
    }

    private Business getOwnedBusiness(Long ownerId, Long businessId) {
        Business business = businessRepository.findById(businessId)
                .orElseThrow(() -> new ResourceNotFoundException("Business", "id", businessId));
        if (!business.getOwner().getId().equals(ownerId)) {
            throw new BusinessException("You do not own this business", HttpStatus.FORBIDDEN);
        }
        return business;
    }

    private List<CounterResponse> getCounterResponses(Long businessId) {
        return counterRepository.findByBusinessId(businessId).stream()
                .map(c -> {
                    int len = (int) queueManager.getQueueLength(c.getId());
                    return CounterResponse.from(c, len);
                })
                .toList();
    }

    private int estimateWait(Long businessId) {
        List<Counter> counters = counterRepository.findByBusinessIdAndActiveTrue(businessId);
        if (counters.isEmpty()) return 0;

        int totalWait = 0;
        int activeCounters = 0;
        for (Counter c : counters) {
            int qLen = (int) queueManager.getQueueLength(c.getId());
            if (qLen > 0) {
                totalWait += qLen * c.getAvgServiceTimeMinutes();
                activeCounters++;
            }
        }
        return activeCounters > 0 ? totalWait / activeCounters : 0;
    }
}

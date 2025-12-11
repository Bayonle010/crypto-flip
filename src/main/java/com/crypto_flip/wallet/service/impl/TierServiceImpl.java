package com.crypto_flip.wallet.service.impl;

import com.bayfi.core.GenericResponse.ApiResponse;
import com.bayfi.core.GenericResponse.ResponseUtil;
import com.bayfi.core.exception.BadRequestException;
import com.bayfi.core.exception.IllegalArgumentException;
import com.bayfi.core.exception.ResourceNotFoundException;
import com.bayfi.core.paginationhelper.PaginationAdapters;
import com.bayfi.core.paginationhelper.PaginationContentResponse;
import com.bayfi.core.security.model.AuthenticationIdentity;
import com.bayfi.user.entity.User;
import com.bayfi.user.enums.UserType;
import com.bayfi.user.repositories.UserRepository;
import com.bayfi.wallet.builder.TierResponseBuilder;
import com.bayfi.wallet.dto.request.TierCreationRequest;
import com.bayfi.wallet.dto.request.TierDefaults;
import com.bayfi.wallet.dto.request.TierUpdateRequest;
import com.bayfi.wallet.dto.response.TierResponse;
import com.bayfi.wallet.dto.response.TierUserResponse;
import com.bayfi.wallet.entity.Tier;
import com.bayfi.wallet.repositories.TierRepository;
import com.bayfi.wallet.repositories.WalletRepository;
import com.bayfi.wallet.repositories.projection.TierIdCount;
import com.bayfi.wallet.service.TierService;
import jakarta.transaction.Transactional;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import java.util.List;
import java.util.Map;
import java.util.UUID;


@Service
public class TierServiceImpl implements TierService {

    private final TierRepository tierRepository;
    private final UserRepository userRepository;
    private final WalletRepository walletRepository;

    public TierServiceImpl(TierRepository tierRepository, UserRepository userRepository, WalletRepository walletRepository) {
        this.tierRepository = tierRepository;
        this.userRepository = userRepository;
        this.walletRepository = walletRepository;
    }

    /**
     * @param request
     * @param authenticationIdentity
     * @return
     */

    @Transactional
    @Override
    public ResponseEntity<ApiResponse> handleTierCreation(TierCreationRequest request, AuthenticationIdentity authenticationIdentity) {
        User user = userRepository.findById(UUID.fromString(authenticationIdentity.getId())).orElse(null);
        if (ObjectUtils.isEmpty(user)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ResponseUtil.error(99, "User not found", null, null));
        }

        if (!user.getUserType().equals(UserType.ADMIN)){
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ResponseUtil.error(99, "Access denied to respond to chat", null, null));
        }

        if (request.level() == 1 && Boolean.TRUE.equals(request.requiresBvnVerified())) {
            throw new BadRequestException("Tier 1 cannot require BVN.");
        }
        // enforce unique level & name at DB level as well
        if (tierRepository.findByLevel(request.level()).isPresent()) {
            throw new BadRequestException("Tier level already exists: " + request.level());
        }

        Tier t = new Tier();
        t.setLevel(request.level());
        t.setName(request.name());
        t.setRequiresBvnVerified(request.requiresBvnVerified());
        t.setDailyDebitLimit(request.dailyDebitLimit());
        t.setDailyCreditLimit(request.dailyCreditLimit());
        t.setRequirement(request.requirement());
        t.setActive(true);                            // always active on create
        t.setCreatedByEmail(user.getEmail());


        tierRepository.save(t);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ResponseUtil.success(0, "Tier "+ request.level() + " createdSuccessfully", "", ""));
    }

    /**
     * @param request
     * @param authenticationIdentity
     * @return
     */
    @Transactional
    @Override
    public ResponseEntity<ApiResponse> handleTierUpdate(int level, TierUpdateRequest request, AuthenticationIdentity authenticationIdentity) {
        User user = userRepository.findById(UUID.fromString(authenticationIdentity.getId())).orElse(null);
        if (ObjectUtils.isEmpty(user)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ResponseUtil.error(99, "User not found", null, null));
        }

        if (!user.getUserType().equals(UserType.ADMIN)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ResponseUtil.error(99, "Access denied to respond to chat", null, null));
        }

        Tier t = tierRepository.findByLevel(level)
                .orElseThrow(()-> new ResourceNotFoundException("Tier not found: " + level));

        if (level == 1 && Boolean.TRUE.equals(request.requiresBvnVerified())) {
            throw new IllegalArgumentException("Tier 1 cannot require BVN.");
        }

        t.setName(request.name());
        t.setRequiresBvnVerified(request.requiresBvnVerified());
        t.setDailyDebitLimit(request.dailyDebitLimit());
        t.setDailyCreditLimit(request.dailyCreditLimit());
        t.setRequirement(request.requirement());
        t.setActive(true);                            // force/keep active on update
        t.setUpdatedByEmail(user.getEmail());

        tierRepository.save(t);

        return ResponseEntity.status(HttpStatus.OK)
                .body(ResponseUtil.success(0, "Tier Updated Successfully", "", ""));

    }


    /**
     * @param level
     * @param defaults
     * @param reactivateIfInactive
     * @return
     */
    @Override
    /** Ensure a tier exists; create with defaults if not. Also re-activate if admin had deactivated it (optional). */
    @Transactional
    public Tier ensureTierWithDefaults(int level, TierDefaults defaults, boolean reactivateIfInactive) {
        var existing = tierRepository.findByLevel(level);
        if (existing.isPresent()) {
            var t = existing.get();
            if (!t.isActive() && reactivateIfInactive) {
                t.setActive(true);
                return tierRepository.save(t);
            }
            return t;
        }
        // Create path (race-safe with unique(level))
        var t = new Tier();
        t.setLevel(level);
        t.setName(defaults.name());
        t.setActive(defaults.active());
        t.setRequiresBvnVerified(defaults.requiresBvnVerified());
        t.setDailyDebitLimit(defaults.dailyDebitLimit());
        t.setDailyCreditLimit(defaults.dailyCreditLimit());
        t.setRequirement(defaults.requirement());
        try {
            return tierRepository.saveAndFlush(t);
        } catch (DataIntegrityViolationException e) {
            // Another thread created it; read and return
            return tierRepository.findByLevel(level).orElseThrow(() -> new IllegalStateException("Tier should exist after upsert attempt", e));
        }
    }

    /**
     * @return
     */
    @Override
    public ResponseEntity<ApiResponse> handleFetchAllTiers(AuthenticationIdentity authenticationIdentity) {
        User user = userRepository.findById(UUID.fromString(authenticationIdentity.getId())).orElse(null);
        if (ObjectUtils.isEmpty(user)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ResponseUtil.error(99, "User not found", null, null));
        }

        if (!user.getUserType().equals(UserType.ADMIN)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ResponseUtil.error(99, "Access denied to respond to chat", null, null));
        }

        // 1) fetch tiers (ordered)
        List<Tier> tiers = tierRepository.findAllByOrderByLevelAsc();

        // 2) counts via projection (single grouped query)
        List<TierIdCount> rows = walletRepository.countUsersGroupedByTierId();
        Map<UUID, Long> countMap = TierResponseBuilder.toCountMap(rows);

        // 3) map to DTOs
        List<TierResponse> response = TierResponseBuilder.toDtoList(tiers, countMap);

        return ResponseEntity.ok(ResponseUtil.success(0, "Tiers list fetched", response, ""));
    }
    /**
     * @param level
     * @param authenticationIdentity
     * @return
     */
    @Override
    public ResponseEntity<ApiResponse> handleFetchTier(int level, AuthenticationIdentity authenticationIdentity) {
        User user = userRepository.findById(UUID.fromString(authenticationIdentity.getId())).orElse(null);
        if (ObjectUtils.isEmpty(user)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ResponseUtil.error(99, "User not found", null, null));
        }

        if (!user.getUserType().equals(UserType.ADMIN)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ResponseUtil.error(99, "Access denied to respond to chat", null, null));
        }

        Tier tier = tierRepository.findByLevel(level).orElseThrow(()-> new ResourceNotFoundException("Resource not found"));
        long count = walletRepository.countByTier_Id(tier.getId());   // <— count users on this tier

        TierResponse response = TierResponseBuilder.toDto(tier, count);

        return ResponseEntity.status(HttpStatus.OK)
                .body(ResponseUtil.success(0, "Tiers list fetched", response, ""));
    }

    /**
     * @param level
     * @param page
     * @param pageSize
     * @param authenticationIdentity
     * @return
     */
    @Override
    public ResponseEntity<ApiResponse> handleFetchTierUsers(int level, Long page, Long pageSize, AuthenticationIdentity authenticationIdentity) {
        User admin = userRepository.findById(UUID.fromString(authenticationIdentity.getId())).orElse(null);
        if (admin == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ResponseUtil.error(99, "User not found", null, null));
        }
        if (!UserType.ADMIN.equals(admin.getUserType())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(ResponseUtil.error(99, "Access denied", null, null));
        }

        // Optional: ensure tier exists (good UX error)
        tierRepository.findByLevel(level).orElseThrow(() -> new ResourceNotFoundException("Tier not found: " + level));

        // Pageable from your helper (deterministic default sort on createdAt,id)
        Pageable pageable = PaginationAdapters.createPageRequest(page, pageSize);

        // Page query
        Page<User> pageData = userRepository.findUsersByTierLevel(level, pageable);

        // Map rows
        List<TierUserResponse> items = pageData.getContent().stream()
                .map(TierResponseBuilder::toDto)
                .toList();

        // Build your pagination shell/meta using the adapters
        PaginationContentResponse meta = PaginationAdapters.toContentResponse(pageData);


        return ResponseEntity.ok(
                ResponseUtil.success(0, "Tier users fetched", items, meta)
        );
    }

}


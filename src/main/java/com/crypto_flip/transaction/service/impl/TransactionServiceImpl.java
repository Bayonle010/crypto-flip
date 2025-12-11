package com.crypto_flip.transaction.service.impl;

import com.crypto_flip.core.GenericResponse.ApiResponse;
import com.crypto_flip.core.GenericResponse.ResponseUtil;
import com.crypto_flip.core.exception.InvalidCredentialException;
import com.crypto_flip.core.exception.ResourceNotFoundException;
import com.crypto_flip.core.paginationhelper.PaginationAdapters;
import com.crypto_flip.core.paginationhelper.PaginationContentResponse;
import com.crypto_flip.core.security.model.AuthenticationIdentity;
import com.crypto_flip.transaction.builder.TransactionBuilder;
import com.crypto_flip.transaction.entity.Transactions;
import com.crypto_flip.transaction.enums.TransactionCategory;
import com.crypto_flip.transaction.enums.TransactionStatus;
import com.crypto_flip.transaction.enums.TransactionType;
import com.crypto_flip.transaction.repository.TransactionRepository;
import com.crypto_flip.transaction.service.TransactionService;
import com.crypto_flip.user.entity.User;
import com.crypto_flip.user.enums.UserType;
import com.crypto_flip.user.repositories.UserRepository;
import com.crypto_flip.wallet.entity.WalletTransaction;
import com.crypto_flip.wallet.repositories.WalletTransactionRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Service("TransactionService")
public class TransactionServiceImpl implements TransactionService {

    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;
    private final WalletTransactionRepository walletTransactionRepository;

    public TransactionServiceImpl(TransactionRepository transactionRepository, UserRepository userRepository, WalletTransactionRepository walletTransactionRepository) {
        this.transactionRepository = transactionRepository;
        this.userRepository = userRepository;
        this.walletTransactionRepository = walletTransactionRepository;
    }


    /**
     * @param page 
     * @param pageSize
     * @param authenticationIdentity
     * @return
     */
    @Override
    public ResponseEntity<ApiResponse> handleFetchTransactionsForUser(Long page, Long pageSize, String search, AuthenticationIdentity authenticationIdentity) {
        User authenticatedUser = userRepository.findById(UUID.fromString(authenticationIdentity.getId())).orElseThrow(()-> new InvalidCredentialException("Unauthorized user"));
        String authenticatedUserId = authenticatedUser.getId().toString();
        if (ObjectUtils.isEmpty(authenticatedUser)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ResponseUtil.error(99, "User not found", null, null));
        }

        if (!authenticatedUser.getUserType().equals(UserType.USER)){
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ResponseUtil.error(99, "Access denied", null, null));
        }

        Pageable pageable = PaginationAdapters.createPageRequest(page, pageSize);


        // Spring Data does the count + paged fetch
        Page<Transactions> paginatedTransactions = transactionRepository.findPageByUserAndSearch(authenticatedUserId, search, pageable);

        String like   = (search == null || search.isBlank()) ? null : "%" + search.trim().toLowerCase() + "%";

        // Turn Spring Page into YOUR PaginationContentResponse shell
        PaginationContentResponse response = PaginationAdapters.toContentResponse(paginatedTransactions);

        // Map entities to  DTO and attach to contents
        response.getContentList().addAll(
                paginatedTransactions.getContent().stream().map(TransactionBuilder::toDtoForUser).toList()
        );

        // provide a cursor for future seek pagination
        if (!paginatedTransactions.isEmpty()) {
            response.setCurrentLastRecord(paginatedTransactions.getContent().get(paginatedTransactions.getContent().size() - 1).getId());
        }

        return ResponseEntity.status(HttpStatus.OK).body(ResponseUtil.success(0, "Transactions fetched", response, ""));

    }

    /**
     * @param transactionId
     * @param authenticationIdentity
     * @return
     */
    @Override
    public ResponseEntity<ApiResponse> handleFetchTransactionLogForUser(UUID transactionId, AuthenticationIdentity authenticationIdentity) {
        User authenticatedUser = userRepository.findById(UUID.fromString(authenticationIdentity.getId())).orElseThrow(()-> new InvalidCredentialException("Unauthorized user"));
        if (ObjectUtils.isEmpty(authenticatedUser)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ResponseUtil.error(99, "User not found", null, null));
        }

        if (!authenticatedUser.getUserType().equals(UserType.USER)){
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ResponseUtil.error(99, "Access denied", null, null));
        }

        Transactions transaction = transactionRepository.findById(transactionId).orElseThrow(()-> new ResourceNotFoundException("transaction not found"));

        return switch (transaction.getTransactionCategory()){
            case BUY_CRYPTO -> handleFetchBuyCryptoTransactionLog(transaction);
            case SELL_CRYPTO -> handleFetchSellCryptoTransactionLog(transaction);
            case AIRTIME -> handleFetchAirtimeTransactionLog(transaction);
            case FUND_WALLET -> handleFetchFundWalletTransactionLog(transaction);
            case WALLET_WITHDRAWAL -> handleFetchWalletWithdrawalTransactionLog(transaction);
            case DATA -> handleFetchDataTransactionLog(transaction);
            case CABLE_TV -> handleFetchCableTvTransactionLog(transaction);
            case REWARD_BONUS -> null;
        };
    }


    /**
     * @param page 
     * @param pageSize
     * @return
     */
    @Override
    public ResponseEntity<ApiResponse> handleFetchTransactionsForAdmin(Long page, Long pageSize, String category, String status, String  search, AuthenticationIdentity authenticationIdentity) {
        User authenticatedUser = userRepository.findById(UUID.fromString(authenticationIdentity.getId())).orElseThrow(()-> new InvalidCredentialException("Unauthorized user"));
        if (ObjectUtils.isEmpty(authenticatedUser)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ResponseUtil.error(99, "User not found", null, null));
        }

        if (!authenticatedUser.getUserType().equals(UserType.ADMIN)){
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ResponseUtil.error(99, "Access denied", null, null));
        }

        Pageable pageable = PaginationAdapters.createPageRequest(page, pageSize);

        // Normalize filters ("all" => null)
        TransactionCategory formattedCategory = TransactionCategory.fromString(category);
        TransactionStatus formattedStatus    = TransactionStatus.fromString(status);
        String like   = (search == null || search.isBlank()) ? null : "%" + search.trim().toLowerCase() + "%";

        // Spring Data does the count + paged fetch
        Page<Transactions> paginatedTransactions = transactionRepository.findPage(formattedCategory, formattedStatus, like, pageable);

        // Turn Spring Page into YOUR PaginationContentResponse shell
        PaginationContentResponse response = PaginationAdapters.toContentResponse(paginatedTransactions);

        // Map entities to  DTO and attach to contents
        response.getContentList().addAll(
                paginatedTransactions.getContent().stream().map(TransactionBuilder::toDtoForAdmin).toList()
        );

         // provide a cursor for future seek pagination
        if (!paginatedTransactions.isEmpty()) {
            response.setCurrentLastRecord(paginatedTransactions.getContent().get(paginatedTransactions.getContent().size() - 1).getId());
        }

        return ResponseEntity.status(HttpStatus.OK).body(ResponseUtil.success(0, "Transactions fetched", response, ""));
    }



    /**
     * @return 
     */
    @Override
    public ResponseEntity<ApiResponse> handleFetchTransactionCategories() {
        var items = Arrays.stream(TransactionCategory.values())
                .map(c -> new EnumResponse(c.name(), c.getDescription())).toList();

        return ResponseEntity.status(HttpStatus.OK).body(ResponseUtil.success(0, "Categories fetched", items, null));
    }


    /**
     * @return 
     */
    @Override
    public ResponseEntity<ApiResponse> handleFetchTransactionStatuses() {
        var items = Arrays.stream(TransactionStatus.values())
                .map(c-> new EnumResponse(c.name(), c.getDescription())).toList();
        return ResponseEntity.status(HttpStatus.OK).body(ResponseUtil.success(0, "Status fetched", items, null));
    }

    /**
     * @return 
     */
    @Override
    public ResponseEntity<ApiResponse> handleFetchTransactionForAdmin(UUID transactionId, AuthenticationIdentity authenticationIdentity) {
        User authenticatedUser = userRepository.findById(UUID.fromString(authenticationIdentity.getId())).orElseThrow(()-> new InvalidCredentialException("Unauthorized user"));
        if (ObjectUtils.isEmpty(authenticatedUser)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ResponseUtil.error(99, "User not found", null, null));
        }

        if (!authenticatedUser.getUserType().equals(UserType.ADMIN)){
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ResponseUtil.error(99, "Access denied", null, null));
        }

        Transactions transaction = transactionRepository.findById(transactionId).orElseThrow(()-> new ResourceNotFoundException("transaction not found"));
        TransactionResponse response = TransactionBuilder.toDtoForAdmin(transaction);
        return ResponseEntity.status(HttpStatus.OK).body(ResponseUtil.success(0, "Transaction fetched", response, null ));
    }

    /**
     * @param transactionId 
     * @return
     */
    @Override
    public ResponseEntity<ApiResponse> handleFetchTransactionLogForAdmin(UUID transactionId, AuthenticationIdentity authenticationIdentity) {
        User authenticatedUser = userRepository.findById(UUID.fromString(authenticationIdentity.getId())).orElseThrow(()-> new InvalidCredentialException("Unauthorized user"));
        if (ObjectUtils.isEmpty(authenticatedUser)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ResponseUtil.error(99, "User not found", null, null));
        }

        if (!authenticatedUser.getUserType().equals(UserType.ADMIN)){
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ResponseUtil.error(99, "Access denied", null, null));
        }

        Transactions transaction = transactionRepository.findById(transactionId).orElseThrow(()-> new ResourceNotFoundException("transaction not found"));

        return switch (transaction.getTransactionCategory()){
            case BUY_GIFT_CARD -> handleFetchBuyGiftCardTransactionLog(transaction);
            case SELL_GIFT_CARD ->  handleFetchSellGiftCardTransactionLog(transaction, authenticationIdentity);
            case BUY_CRYPTO -> handleFetchBuyCryptoTransactionLog(transaction);
            case SELL_CRYPTO -> handleFetchSellCryptoTransactionLog(transaction);
            case AIRTIME -> handleFetchAirtimeTransactionLog(transaction);
            case FUND_WALLET -> handleFetchFundWalletTransactionLog(transaction);
            case WALLET_WITHDRAWAL -> handleFetchWalletWithdrawalTransactionLog(transaction);
            case DATA -> handleFetchDataTransactionLog(transaction);
            case CABLE_TV -> handleFetchCableTvTransactionLog(transaction);
            case REWARD_BONUS -> null;
        };
    }

    /**
     * @param amount
     * @param currency
     * @param receiverId
     * @param receiverName
     * @param walletRef
     * @param balanceBefore
     * @param balanceAfter
     * @param transactionReference
     * @param description
     * @param details
     * @param transactionType
     * @param transactionStatus
     * @param transactionCategory
     * @return
     */
    @Override
    public Transactions createTransaction(BigDecimal amount, String currency, String receiverId, String receiverName, String walletRef,
                                          BigDecimal balanceBefore, BigDecimal balanceAfter,
                                          String transactionReference, String description, String details, TransactionType transactionType,
                                          TransactionStatus transactionStatus, TransactionCategory transactionCategory) {
        return TransactionBuilder.buildTransaction(amount, currency,receiverId,receiverName, walletRef, balanceBefore, balanceAfter,transactionReference,
                description, details, transactionType,transactionStatus, transactionCategory);
    }

    /**
     * @param newTransaction
     */
    @Override
    public void logWalletTransaction(Transactions newTransaction) {
        WalletTransaction walletTransaction = TransactionBuilder.buildWalletTransaction(newTransaction);
        walletTransactionRepository.save(walletTransaction);
    }





    private ResponseEntity<ApiResponse> handleFetchSellCryptoTransactionLog(Transactions txn){
//        TODO
        return null;
    }
    private ResponseEntity<ApiResponse> handleFetchBuyCryptoTransactionLog(Transactions txn){
//        TODO
        return null;
    }

}








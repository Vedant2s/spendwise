package com.spendwise.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.spendwise.dto.AccountDetailsResponse;
import com.spendwise.dto.CreateAccountRequest;
import com.spendwise.dto.CreateAccountResponse;
import com.spendwise.dto.ExpenseInPeriodResponse;
import com.spendwise.dto.TransactionResponse;
import com.spendwise.dto.Type;
import com.spendwise.dto.UpdateAccountRequest;
import com.spendwise.exception.customException.CurrencyNotAvailable;
import com.spendwise.model.Currency;
import com.spendwise.model.Account;
import com.spendwise.model.Transaction;
import com.spendwise.model.TransactionType;
import com.spendwise.repository.AccountRepository;
import com.spendwise.repository.CurrencyRepository;
import com.spendwise.repository.TransactionRepository;
import com.spendwise.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AccountService {
        private final AccountRepository accountRepo;
        private final UserRepository userRepository;
        private final TransactionRepository transactionRepository;
        private final CurrencyRepository currencyRepository;

        public CreateAccountResponse create(CreateAccountRequest request, String email) {
                var user = userRepository.findByEmail(email)
                                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
                if (request.type() != Type.CASH &&
                                (request.accountNumber() == null ||
                                                request.accountNumber().isBlank())) {

                        throw new IllegalArgumentException(
                                        "Account number is required for bank accounts");
                }
                String accountNumber = request.accountNumber();
                if (accountNumber == null || accountNumber.isBlank())
                        accountNumber = null;
                Currency currency = currencyRepository.findById(request.currencyId())
                                .orElseThrow(CurrencyNotAvailable::new);
                var newAccount = Account.builder()
                                .accountType(request.type())
                                .name(request.name())
                                .user(user)
                                .currentBalance(request.initialBalance())
                                .accountNumber(accountNumber)
                                .currency(currency)
                                .build();
                accountRepo.save(newAccount);
                return CreateAccountResponse.builder()
                                .balance(newAccount.getCurrentBalance())
                                .id(newAccount.getAccountId())
                                .name(newAccount.getName())
                                .type(newAccount.getAccountType())
                                .accountNumber(accountNumber)
                                .build();
        }

        public List<AccountDetailsResponse> getAll(String email) {
                var user = userRepository.findByEmail(email)
                                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
                var accounts = accountRepo.findByUser(user);
                return accounts.stream()
                                .map(account -> AccountDetailsResponse.builder()
                                                .accountNumber(account.getAccountNumber())
                                                .balance(account.getCurrentBalance())
                                                .id(account.getAccountId())
                                                .name(account.getName())
                                                .type(account.getAccountType())
                                                .currencyId(account.getCurrency().getCurrencyId())
                                                .currencyCode(account.getCurrency().getCurrencyCode())
                                                .build())
                                .toList();
        }

        public AccountDetailsResponse getById(String email, Long accountId) {
                var user = userRepository.findByEmail(email)
                                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
                Account account = accountRepo.findByAccountIdAndUser(accountId, user)
                                .orElseThrow(() -> new IllegalArgumentException("Account not found"));
                return toDetailsResponse(account);
        }

        public AccountDetailsResponse update(String email, Long accountId, UpdateAccountRequest request) {
                var user = userRepository.findByEmail(email)
                                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
                Account account = accountRepo.findByAccountIdAndUser(accountId, user)
                                .orElseThrow(() -> new IllegalArgumentException("Account not found"));

                if (request.name() != null) {
                        account.setName(request.name());
                }
                if (request.type() != null) {
                        account.setAccountType(request.type());
                }
                if (request.initialBalance() != null) {
                        account.setCurrentBalance(request.initialBalance());
                }
                if (request.currencyId() != null) {
                        Currency currency = currencyRepository.findById(request.currencyId())
                                        .orElseThrow(CurrencyNotAvailable::new);
                        account.setCurrency(currency);
                }
                if (request.accountNumber() != null) {
                        account.setAccountNumber(request.accountNumber());
                }

                if (account.getAccountType() == Type.CASH) {
                        account.setAccountNumber(null);
                } else if (account.getAccountNumber() == null ||
                                account.getAccountNumber().isBlank()) {
                        throw new IllegalArgumentException(
                                        "Account number is required for bank accounts");
                }

                return toDetailsResponse(accountRepo.save(account));
        }

        @Transactional
        public void delete(String email, Long accountId) {
                var user = userRepository.findByEmail(email)
                                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
                Account account = accountRepo.findByAccountIdAndUser(accountId, user)
                                .orElseThrow(() -> new IllegalArgumentException("Account not found"));

                var transactions = transactionRepository.findByAccount(account);
                transactions.forEach(transaction -> transaction.setAccount(null));
                transactionRepository.saveAll(transactions);
                accountRepo.delete(account);
        }

        private AccountDetailsResponse toDetailsResponse(Account account) {
                return AccountDetailsResponse.builder()
                                .accountNumber(account.getAccountNumber())
                                .balance(account.getCurrentBalance())
                                .id(account.getAccountId())
                                .name(account.getName())
                                .type(account.getAccountType())
                                .currencyId(account.getCurrency().getCurrencyId())
                                .currencyCode(account.getCurrency().getCurrencyCode())
                                .build();
        }

        public List<TransactionResponse> getRecordsInPeriod(String email, String period) {
                var user = userRepository.findByEmail(email)
                                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
                var accounts = accountRepo.findByUser(user);
                int days = switch (period.toUpperCase()) {
                        case "7D" -> 7;
                        case "30D" -> 30;
                        case "12W" -> 84;

                        default -> throw new IllegalArgumentException(
                                        "Invalid period. Allowed values: 7D, 30D, 12W");
                };
                LocalDate endDate = LocalDate.now();
                LocalDate startDate = endDate.minusDays(days - 1L);
                var transactions = transactionRepository.findAllByAccountInAndTimeStampBetweenOrderByTimeStampDesc(
                                accounts, startDate, endDate);
                List<TransactionResponse> transRespList = new ArrayList<>();
                for (Transaction trans : transactions) {
                        transRespList.add(
                                        TransactionResponse.builder()
                                                        .amount(trans.getAmount())
                                                        .category(trans.getCategory().getCategoryName())
                                                        .date(trans.getTimeStamp())
                                                        .currCode(trans.getAccount().getCurrency().getCurrencyCode())
                                                        .type(trans.getTransactionType())
                                                        .build());
                }
                return transRespList;
        }

        public List<ExpenseInPeriodResponse> getExpenseRecordsInPeriod(String email, String period, Long accountId) {
                var user = userRepository.findByEmail(email)
                                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
                Account account = accountRepo
                                .findByAccountIdAndUser(accountId, user)
                                .orElseThrow(() -> new IllegalArgumentException("Account not found"));
                int days = switch (period.toUpperCase()) {
                        case "7D" -> 7;
                        case "30D" -> 30;
                        case "12W" -> 84;

                        default -> throw new IllegalArgumentException(
                                        "Invalid period. Allowed values: 7D, 30D, 12W");
                };
                LocalDate endDate = LocalDate.now();
                LocalDate startDate = endDate.minusDays(days - 1L);
                var transactions = transactionRepository.findExpensesByCategory(account, TransactionType.EXPENSE,
                                startDate, endDate);
                List<ExpenseInPeriodResponse> expenseInPeriodResponses = new ArrayList<>();
                BigDecimal totalExpense = BigDecimal.ZERO;
                for (Transaction trans : transactions) {
                        totalExpense = totalExpense.add(trans.getAmount());
                }
                for (Transaction trans : transactions) {
                        expenseInPeriodResponses.add(
                                        ExpenseInPeriodResponse.builder()
                                                        .amount(trans.getAmount())
                                                        .categoryName(trans.getCategory().getCategoryName())
                                                        .currCode(trans.getAccount().getCurrency().getCurrencyCode())
                                                        .percentage(
                                                                        trans.getAmount().divide(totalExpense)
                                                                                        .setScale(2, RoundingMode.HALF_UP)
                                                                                        .doubleValue())
                                                        .build());
                }
                return expenseInPeriodResponses;
        }
}

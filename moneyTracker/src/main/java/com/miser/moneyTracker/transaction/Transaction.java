package com.miser.moneyTracker.transaction;

import com.miser.moneyTracker.account.Account;
import com.miser.moneyTracker.category.Category;
import com.miser.moneyTracker.category.SubCategory;
import com.miser.moneyTracker.creditcard.CreditCard;
import com.miser.moneyTracker.merchant.Merchant;
import com.miser.moneyTracker.statement.Statement;
import com.miser.moneyTracker.user.User;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "transactions")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Transaction {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "account_id")
    private Account account;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "credit_card_id")
    private CreditCard creditCard;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "statement_id")
    private Statement statement;

    @Column(name = "transaction_date", nullable = false)
    private LocalDate transactionDate;

    private String description;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "merchant_id")
    private Merchant merchant;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    private Category category;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sub_category_id")
    private SubCategory subCategory;

    @Column(nullable = false)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(name = "transaction_type", nullable = false)
    private TransactionType transactionType;

    private BigDecimal balance;

    @Column(nullable = false)
    private String currency;

    private String reference;
    private String remarks;

    /** Brand behind the payee (e.g. "Zomato"), set by the user or a payee rule. */
    private String brand;

    /** How it was paid: see {@link PaymentMethods}. */
    @Column(name = "payment_method")
    private String paymentMethod;

    /** Movement between the user's own accounts/cards; excluded from income and spend. */
    @Column(name = "is_transfer", nullable = false)
    @Builder.Default
    private boolean transfer = false;

    /** The matching leg of a detected transfer, if any. */
    @Column(name = "transfer_pair_id")
    private Long transferPairId;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() { createdAt = LocalDateTime.now(); }
}

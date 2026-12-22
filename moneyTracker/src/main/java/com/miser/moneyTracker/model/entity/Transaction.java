package com.miser.moneyTracker.model.entity;

import com.miser.moneyTracker.model.entity.Account;
import com.miser.moneyTracker.model.entity.Category;
import com.miser.moneyTracker.model.entity.CreditCard;
import com.miser.moneyTracker.model.entity.Merchant;
import com.miser.moneyTracker.model.entity.Statement;
import com.miser.moneyTracker.model.entity.SubCategory;
import com.miser.moneyTracker.model.entity.User;
import com.miser.moneyTracker.model.enums.TransactionType;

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

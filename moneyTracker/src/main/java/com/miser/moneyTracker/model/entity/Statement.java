package com.miser.moneyTracker.model.entity;

import com.miser.moneyTracker.model.entity.Account;
import com.miser.moneyTracker.model.entity.CreditCard;
import com.miser.moneyTracker.model.entity.User;
import com.miser.moneyTracker.model.enums.StatementType;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "statements")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Statement {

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

    @Enumerated(EnumType.STRING)
    @Column(name = "statement_type", nullable = false)
    private StatementType statementType;

    /** Storage key of the uploaded file; null once the original is deleted after parsing. */
    @Column(name = "file_url")
    private String fileUrl;

    private String checksum;

    @Column(nullable = false)
    private String status;

    @Column(name = "uploaded_at", nullable = false, updatable = false)
    private LocalDateTime uploadedAt;

    @Column(name = "from_date")
    private LocalDate fromDate;

    @Column(name = "to_date")
    private LocalDate toDate;

    /** Issuer code detected from the document (e.g. "HDFC"), or the linked bank. */
    private String issuer;

    @Column(name = "parser_layout")
    private String parserLayout;

    @PrePersist
    protected void onCreate() { uploadedAt = LocalDateTime.now(); }
}

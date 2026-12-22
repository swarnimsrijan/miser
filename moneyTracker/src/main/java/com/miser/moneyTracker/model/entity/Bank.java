package com.miser.moneyTracker.model.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "banks")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Bank {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;

    private String logo;

    @Column(nullable = false)
    private String country;

    /** BANK, or WALLET for wallet providers (Paytm, Amazon Pay, ...). */
    @Column(nullable = false)
    @Builder.Default
    private String kind = KIND_BANK;

    public static final String KIND_BANK = "BANK";
    public static final String KIND_WALLET = "WALLET";

    public boolean isWallet() { return KIND_WALLET.equals(kind); }
}

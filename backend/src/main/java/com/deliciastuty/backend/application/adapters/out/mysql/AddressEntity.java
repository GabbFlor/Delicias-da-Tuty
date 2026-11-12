package com.deliciastuty.backend.application.adapters.out.mysql;

import com.deliciastuty.backend.application.domain.enums.BrazilianState;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder

@Data
@Entity
@Table(
        name = "address",
        indexes = {
                @Index(name = "idx_address_user_id", columnList = "user_id"),
                @Index(name = "idx_address_postal_code", columnList = "postalCode"),
                @Index(name = "idx_address_street", columnList = "street"),
                @Index(name = "idx_address_user_main", columnList = "user_id, mainAddress")
        }
)
public class AddressEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    // LAZY manda carregar somente address na query, e só carrega user quando necessário (evita probleema de n+1)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private UserEntity user;

    @Column(name = "street", nullable = false)
    private String street;

    @Column(name = "number", nullable = false)
    private String number;

    @Column(name = "complement")
    private String complement;

    @Column(name = "neighborhood", nullable = false)
    private String neighborhood;

    @Column(name = "city", nullable = false)
    private String city;

    @Column(name = "postalCode", nullable = false, length = 11)
    private String postalCode;

    // ex: SP, MG...
    @Enumerated(EnumType.STRING)
    @Column(name = "state", length = 2)
    private BrazilianState state;

    @Column(name = "latitude", precision = 10, scale = 8) //pode ser null
    private BigDecimal latitude;

    @Column(name = "longitude", precision = 10, scale = 8) //pode ser null
    private BigDecimal longitude;

    @Column(name = "mainAddress")
    private Boolean mainAddress;
}

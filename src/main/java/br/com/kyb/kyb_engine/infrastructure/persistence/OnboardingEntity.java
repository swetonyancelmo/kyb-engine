package br.com.kyb.kyb_engine.infrastructure.persistence;

import br.com.kyb.kyb_engine.domain.model.CompanySnapshot;
import br.com.kyb.kyb_engine.domain.model.OnboardingStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "onboarding_requests")
@Getter
@Setter
@NoArgsConstructor
public class OnboardingEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, length = 14)
    private String cnpj;

    @Column(name = "company_name")
    private String companyName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private OnboardingStatus status;

    @Column(name = "risk_score", nullable = false)
    private Integer riskScore;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "risk_reasons", columnDefinition = "jsonb", nullable = false)
    private List<String> riskReasons = new ArrayList<>();

    @Column(name = "callback_url", length = 500)
    private String callbackUrl;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "raw_snapshots",columnDefinition = "jsonb")
    private CompanySnapshot rawSnapshot;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public OnboardingEntity(String cnpj, String companyName, OnboardingStatus status,
                            Integer riskScore, List<String> riskReasons, String callbackUrl,
                            CompanySnapshot rawSnapshot) {
        this.cnpj = cnpj;
        this.companyName = companyName;
        this.status = status;
        this.riskScore = riskScore;
        this.riskReasons = riskReasons != null ? new ArrayList<>(riskReasons) : new ArrayList<>();
        this.callbackUrl = callbackUrl;
        this.rawSnapshot = rawSnapshot;
    }

    @PrePersist
    void onCreate() {
        Instant now = Instant.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    void onUpdate() {
        this.updatedAt = Instant.now();
    }

}

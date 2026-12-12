package br.com.kyb.kyb_engine.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface OnboardingRepository extends JpaRepository<OnboardingEntity, UUID> {
}

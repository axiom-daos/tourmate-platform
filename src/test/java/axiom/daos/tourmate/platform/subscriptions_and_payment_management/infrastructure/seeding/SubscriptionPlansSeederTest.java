package axiom.daos.tourmate.platform.subscriptions_and_payment_management.infrastructure.seeding;

import axiom.daos.tourmate.platform.shared.application.result.Result;
import axiom.daos.tourmate.platform.subscriptions_and_payment_management.application.commandservices.PlanCommandService;
import axiom.daos.tourmate.platform.subscriptions_and_payment_management.domain.model.commands.CreatePlanCommand;
import axiom.daos.tourmate.platform.subscriptions_and_payment_management.domain.model.valueobjects.PaymentStatus;
import axiom.daos.tourmate.platform.subscriptions_and_payment_management.domain.model.valueobjects.SubscriptionStatus;
import axiom.daos.tourmate.platform.subscriptions_and_payment_management.domain.repositories.PlanRepository;
import axiom.daos.tourmate.platform.subscriptions_and_payment_management.infrastructure.persistence.jpa.entities.PaymentPersistenceEntity;
import axiom.daos.tourmate.platform.subscriptions_and_payment_management.infrastructure.persistence.jpa.entities.SubscriptionPersistenceEntity;
import axiom.daos.tourmate.platform.subscriptions_and_payment_management.infrastructure.persistence.jpa.repositories.PaymentPersistenceRepository;
import axiom.daos.tourmate.platform.subscriptions_and_payment_management.infrastructure.persistence.jpa.repositories.SubscriptionPersistenceRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SubscriptionPlansSeederTest {

    @Mock
    private PlanRepository planRepository;

    @Mock
    private PlanCommandService planCommandService;

    @Mock
    private SubscriptionPersistenceRepository subscriptionPersistenceRepository;

    @Mock
    private PaymentPersistenceRepository paymentPersistenceRepository;

    @InjectMocks
    private SubscriptionPlansSeeder seeder;

    @Test
    void seedPlans_normalizesPreNovemberDatesAndPreservesNovemberOrDecemberDates() {
        when(planRepository.existsByName(anyString())).thenReturn(true);

        var augustSub = new SubscriptionPersistenceEntity(
                2L, 1L, SubscriptionStatus.ACTIVE,
                Date.from(Instant.parse("2026-08-15T09:30:00Z")), null
        );
        var pendingSub = new SubscriptionPersistenceEntity(
                3L, 3L, SubscriptionStatus.PENDING, null, null
        );
        var decSub = new SubscriptionPersistenceEntity(
                4L, 2L, SubscriptionStatus.ACTIVE,
                Date.from(Instant.parse("2026-12-01T14:00:00Z")), null
        );
        when(subscriptionPersistenceRepository.findAll()).thenReturn(List.of(augustSub, pendingSub, decSub));

        var septPayment = new PaymentPersistenceEntity(
                3L, 3L, new BigDecimal("199.00"), "USD", PaymentStatus.PENDING,
                Date.from(Instant.parse("2026-09-28T16:00:00Z")), "TXN-0003"
        );
        var novPayment = new PaymentPersistenceEntity(
                2L, 1L, new BigDecimal("29.00"), "USD", PaymentStatus.PAID,
                Date.from(Instant.parse("2026-11-15T09:20:00Z")), "TXN-0002"
        );
        when(paymentPersistenceRepository.findAll()).thenReturn(List.of(septPayment, novPayment));

        seeder.seedPlans();

        assertEquals(Instant.parse("2026-11-15T09:30:00Z"), augustSub.getActivatedAt().toInstant());
        assertNull(pendingSub.getActivatedAt());
        assertEquals(Instant.parse("2026-12-01T14:00:00Z"), decSub.getActivatedAt().toInstant());
        assertEquals(Instant.parse("2026-11-28T16:00:00Z"), septPayment.getRequestedAt().toInstant());
        assertEquals(Instant.parse("2026-11-15T09:20:00Z"), novPayment.getRequestedAt().toInstant());

        verify(subscriptionPersistenceRepository).saveAll(List.of(augustSub));
        verify(paymentPersistenceRepository).saveAll(List.of(septPayment));
        verify(planCommandService, never()).handle(any(CreatePlanCommand.class));
    }

    @Test
    void seedPlans_skipsSaveWhenAllDatesAlreadyNovemberOrLater() {
        when(planRepository.existsByName(anyString())).thenReturn(false);
        when(planCommandService.handle(any(CreatePlanCommand.class))).thenReturn(Result.success(1L));
        when(subscriptionPersistenceRepository.findAll()).thenReturn(List.of(
                new SubscriptionPersistenceEntity(1L, 2L, SubscriptionStatus.ACTIVE,
                        Date.from(Instant.parse("2026-11-12T10:00:00Z")), null)
        ));
        when(paymentPersistenceRepository.findAll()).thenReturn(List.of(
                new PaymentPersistenceEntity(1L, 2L, new BigDecimal("79.00"), "USD", PaymentStatus.PAID,
                        Date.from(Instant.parse("2026-11-12T09:55:00Z")), "TXN-0001")
        ));

        seeder.seedPlans();

        verify(subscriptionPersistenceRepository, never()).saveAll(any());
        verify(paymentPersistenceRepository, never()).saveAll(any());
    }
}

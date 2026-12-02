package axiom.daos.tourmate.platform.subscriptions_and_payment_management.infrastructure.seeding;

import axiom.daos.tourmate.platform.shared.application.result.ApplicationError;
import axiom.daos.tourmate.platform.shared.application.result.Result;
import axiom.daos.tourmate.platform.subscriptions_and_payment_management.application.commandservices.PlanCommandService;
import axiom.daos.tourmate.platform.subscriptions_and_payment_management.domain.model.commands.CreatePlanCommand;
import axiom.daos.tourmate.platform.subscriptions_and_payment_management.domain.repositories.PlanRepository;
import axiom.daos.tourmate.platform.subscriptions_and_payment_management.infrastructure.persistence.jpa.repositories.PaymentPersistenceRepository;
import axiom.daos.tourmate.platform.subscriptions_and_payment_management.infrastructure.persistence.jpa.repositories.SubscriptionPersistenceRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Date;

/**
 * Database seeder that bootstraps standard commercial TourMate subscription plans
 * on application startup and aligns pre-November seeded billing dates to November 2026.
 */
@Component
public class SubscriptionPlansSeeder {

    private static final Logger LOGGER = LoggerFactory.getLogger(SubscriptionPlansSeeder.class);
    private static final Instant NOVEMBER_2026_START = Instant.parse("2026-11-01T00:00:00Z");

    private final PlanRepository planRepository;
    private final PlanCommandService planCommandService;
    private final SubscriptionPersistenceRepository subscriptionPersistenceRepository;
    private final PaymentPersistenceRepository paymentPersistenceRepository;

    public SubscriptionPlansSeeder(
            PlanRepository planRepository,
            PlanCommandService planCommandService,
            SubscriptionPersistenceRepository subscriptionPersistenceRepository,
            PaymentPersistenceRepository paymentPersistenceRepository
    ) {
        this.planRepository = planRepository;
        this.planCommandService = planCommandService;
        this.subscriptionPersistenceRepository = subscriptionPersistenceRepository;
        this.paymentPersistenceRepository = paymentPersistenceRepository;
    }

    @EventListener(ApplicationReadyEvent.class)
    @Transactional
    public void seedPlans() {
        seedPlanIfNotExists("Explorer", new BigDecimal("29.00"), "USD",
                "Starter tier for boutique operators. Up to 5 active tours with essential tracking.", 5);

        seedPlanIfNotExists("Pro Trekker", new BigDecimal("79.00"), "USD",
                "Professional tier with up to 20 active tours, custom branding, and priority support.", 20);

        seedPlanIfNotExists("Enterprise Expedition", new BigDecimal("199.00"), "USD",
                "Comprehensive enterprise tier with up to 100 active tours and dedicated support.", 100);

        normalizeLegacyDatesToNovember();
    }

    /**
     * Shifts legacy pre-November 2026 subscription activations and payment timestamps into November 2026
     * while leaving November/December 2026 records untouched (idempotent across restarts).
     */
    void normalizeLegacyDatesToNovember() {
        var updatedSubscriptions = subscriptionPersistenceRepository.findAll().stream()
                .filter(sub -> isBeforeNovember2026(sub.getActivatedAt()))
                .peek(sub -> sub.setActivatedAt(shiftToNovember2026(sub.getActivatedAt())))
                .toList();
        if (!updatedSubscriptions.isEmpty()) {
            subscriptionPersistenceRepository.saveAll(updatedSubscriptions);
            LOGGER.info("Normalized {} legacy subscription activation date(s) to November 2026", updatedSubscriptions.size());
        }

        var updatedPayments = paymentPersistenceRepository.findAll().stream()
                .filter(payment -> isBeforeNovember2026(payment.getRequestedAt()))
                .peek(payment -> payment.setRequestedAt(shiftToNovember2026(payment.getRequestedAt())))
                .toList();
        if (!updatedPayments.isEmpty()) {
            paymentPersistenceRepository.saveAll(updatedPayments);
            LOGGER.info("Normalized {} legacy payment request date(s) to November 2026", updatedPayments.size());
        }
    }

    private static boolean isBeforeNovember2026(Date date) {
        return date != null && date.toInstant().isBefore(NOVEMBER_2026_START);
    }

    private static Date shiftToNovember2026(Date original) {
        var utc = OffsetDateTime.ofInstant(original.toInstant(), ZoneOffset.UTC);
        return Date.from(utc.withYear(2026).withMonth(11).toInstant());
    }

    private void seedPlanIfNotExists(String name, BigDecimal price, String currency, String description, int maxActiveTours) {
        if (!planRepository.existsByName(name)) {
            var command = new CreatePlanCommand(name, price, currency, description, maxActiveTours);
            var result = planCommandService.handle(command);
            if (result instanceof Result.Success<Long, ApplicationError> success) {
                LOGGER.info("Seeded subscription plan '{}' with id {}", name, success.value());
            } else if (result instanceof Result.Failure<Long, ApplicationError> failure) {
                LOGGER.warn("Failed to seed subscription plan '{}': {}", name, failure.error().message());
            }
        }
    }
}

package axiom.daos.tourmate.platform.safety_and_incident_management.application.internal.security;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.function.Function;

@Component
public class SafetyRolePolicyUsageExample {

    private final SafetyAccessContextResolver contextResolver;
    private final SafetyAccessPolicyService policyService;

    public SafetyRolePolicyUsageExample(
            SafetyAccessContextResolver contextResolver,
            SafetyAccessPolicyService policyService
    ) {
        this.contextResolver = contextResolver;
        this.policyService = policyService;
    }

    public <T> List<T> filterCollectionForActor(
            List<T> items,
            Function<T, Long> ownerUserIdExtractor,
            Function<T, Long> expeditionIdExtractor
    ) {
        SafetyAccessContext context = contextResolver.resolveCurrentContext();
        return policyService.filterByScope(context, items, ownerUserIdExtractor, expeditionIdExtractor);
    }

    public void checkAlertStatusUpdate(Long alertOwnerUserId, Long alertExpeditionId) {
        SafetyAccessContext context = contextResolver.resolveCurrentContext();
        policyService.assertCanManageAlertStatus(context, alertOwnerUserId, alertExpeditionId);
    }

    public void checkCsvExport() {
        SafetyAccessContext context = contextResolver.resolveCurrentContext();
        policyService.assertCanExportMonitoringCsv(context);
    }
}
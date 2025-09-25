package io.quarkus.ts.hibernate.startup.offline.pu.defaults.orm;

import jakarta.enterprise.context.RequestScoped;
import jakarta.enterprise.inject.Instance;
import jakarta.inject.Inject;
import jakarta.ws.rs.core.UriInfo;

import io.quarkus.arc.Arc;
import io.quarkus.hibernate.orm.PersistenceUnitExtension;
import io.quarkus.hibernate.orm.runtime.tenant.TenantResolver;
import io.quarkus.logging.Log;
import io.quarkus.vertx.http.runtime.CurrentVertxRequest;

@PersistenceUnitExtension
@RequestScoped
public class CustomTenantResolver implements TenantResolver {

    @Inject
    Instance<UriInfo> uriInfo;

    @Inject
    Instance<RequestScopedData> requestScopedData;

    @Override
    public String getDefaultTenantId() {
        return resolveTenantIdInternal();
    }

    @Override
    public String resolveTenantId() {
        return resolveTenantIdInternal();
    }

    private String resolveTenantIdInternal() {
        if (Arc.container().requestContext().isActive()) {
            boolean activeHttpRequest = Arc.container().instance(CurrentVertxRequest.class).get().getCurrent() != null;
            if (activeHttpRequest) {
                requestScopedData.get().loadCredentials();
                String tenant = uriInfo.get().getPathParameters().getFirst("tenant");
                if (tenant != null && !tenant.isEmpty()) {
                    Log.debug("Resolved tenant " + tenant);
                    return tenant;
                }
                throw new IllegalStateException("Tenant not found");
            }
        }
        return "";
    }
}

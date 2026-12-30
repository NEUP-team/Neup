import {
    breadcrumbsIntegration,
    browserApiErrorsIntegration,
    dedupeIntegration,
    eventFiltersIntegration,
    functionToStringIntegration,
    globalHandlersIntegration,
    httpContextIntegration,
    init,
    linkedErrorsIntegration
} from "@sentry/browser";
import { createEventFilter, removeQuery, trackLeaving } from "./filter.js";

const BROWSER_ID_KEY = "neup.browserId";

if (SENTRY_DSN) {
    init({
        dsn: SENTRY_DSN,
        environment: SENTRY_ENVIRONMENT,
        release: SENTRY_RELEASE,
        defaultIntegrations: false,
        integrations: [
            eventFiltersIntegration(),
            functionToStringIntegration(),
            browserApiErrorsIntegration(),
            globalHandlersIntegration(),
            linkedErrorsIntegration(),
            dedupeIntegration(),
            httpContextIntegration(),
            breadcrumbsIntegration({ console: false, dom: false, sentry: false, xhr: false })
        ],
        dataCollection: {
            userInfo: false,
            cookies: false,
            httpHeaders: false,
            httpBodies: [],
            urlQueryParams: false
        },
        sendClientReports: false,
        initialScope: { user: { id: browserId() } },
        beforeBreadcrumb: removeQueryFromBreadcrumb,
        beforeSend: createEventFilter({
            origin: location.origin,
            userAgent: navigator.userAgent,
            isLeaving: trackLeaving(window)
        })
    });
}

function browserId() {
    try {
        const savedId = localStorage.getItem(BROWSER_ID_KEY);
        if (savedId) return savedId;

        const newId = crypto.randomUUID();
        localStorage.setItem(BROWSER_ID_KEY, newId);
        return newId;
    } catch {
        return undefined;
    }
}

function removeQueryFromBreadcrumb(breadcrumb) {
    const data = breadcrumb.data ?? {};
    for (const key of ["url", "from", "to"]) {
        if (data[key]) data[key] = removeQuery(data[key]);
    }
    return breadcrumb;
}
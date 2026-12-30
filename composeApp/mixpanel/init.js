import mixpanel from "mixpanel-browser/src/loaders/loader-module-core";

const SENT_PROPERTIES = [
    "token",
    "time",
    "distinct_id",
    "$device_id",
    "$user_id",
    "$anon_distinct_id",
    "$insert_id",
    "$browser",
    "$os",
    "$screen_width"
];

const CONSENT_KEY = `__mp_opt_in_out_${MIXPANEL_TOKEN}`;

let isTracking = false;

if (MIXPANEL_TOKEN) {
    mixpanel.init(MIXPANEL_TOKEN, {
        autocapture: false,
        track_pageview: false,
        record_sessions_percent: 0,
        persistence: "localStorage",
        consent_mode: "require_consent",
        ip: false,
        save_referrer: false,
        track_marketing: false,
        stop_utm_persistence: true,
        skip_first_touch_marketing: true,
        hooks: { before_send_events: filterEvent }
    });
    window.addEventListener("storage", stopWhenConsentCleared);
}

export function track(name, eventProperties) {
    if (isTracking) mixpanel.track(name, { eventProperties });
}

export function identify(userId) {
    if (!MIXPANEL_TOKEN) return;
    if (!isTracking) mixpanel.opt_in_tracking({ track: null });
    mixpanel.identify(userId);
    isTracking = true;
}

export function reset() {
    if (!MIXPANEL_TOKEN) return;
    isTracking = false;
    mixpanel.clear_opt_in_out_tracking();
}

function stopWhenConsentCleared(event) {
    const isConsentCleared = event.key === null || event.key === CONSENT_KEY;
    if (isConsentCleared && event.newValue === null) isTracking = false;
}

function filterEvent(event) {
    const { eventProperties, ...properties } = event.properties;
    const sentProperties = Object.fromEntries(
        Object.entries(properties).filter(([key]) => SENT_PROPERTIES.includes(key))
    );
    return { ...event, properties: { ...sentProperties, ...eventProperties } };
}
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

if (MIXPANEL_TOKEN) {
    mixpanel.init(MIXPANEL_TOKEN, {
        autocapture: false,
        track_pageview: false,
        record_sessions_percent: 0,
        persistence: "localStorage",
        ip: false,
        save_referrer: false,
        track_marketing: false,
        stop_utm_persistence: true,
        skip_first_touch_marketing: true,
        hooks: { before_send_events: filterEvent }
    });
}

export function track(name, eventProperties) {
    if (MIXPANEL_TOKEN) mixpanel.track(name, { eventProperties });
}

export function identify(userId) {
    if (MIXPANEL_TOKEN) mixpanel.identify(userId);
}

export function reset() {
    if (MIXPANEL_TOKEN && mixpanel.get_property("$user_id")) mixpanel.reset();
}

function filterEvent(event) {
    const { eventProperties, ...properties } = event.properties;
    const sentProperties = Object.fromEntries(
        Object.entries(properties).filter(([key]) => SENT_PROPERTIES.includes(key))
    );
    return { ...event, properties: { ...sentProperties, ...eventProperties } };
}
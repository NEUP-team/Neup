const SHORT_LINK_HOST = "youtu.be";
const HOSTS = [
    "youtube.com",
    "www.youtube.com",
    "m.youtube.com",
    "music.youtube.com",
    "youtube-nocookie.com",
    "www.youtube-nocookie.com"
];
const VIDEO_ID_PATH = /^\/(?:shorts|embed|live|v)\/([^/]*)/;
const VIDEO_ID = /^[A-Za-z0-9_-]{11}$/;

export function youtubeThumbnailUrlOf(videoUrl) {
    const videoId = videoIdOf(videoUrl);
    return VIDEO_ID.test(videoId) ? `https://i.ytimg.com/vi/${videoId}/hqdefault.jpg` : null;
}

function videoIdOf(videoUrl) {
    if (!URL.canParse(videoUrl)) return "";

    const { hostname, pathname, searchParams } = new URL(videoUrl);
    if (hostname === SHORT_LINK_HOST) return pathname.split("/")[1];
    if (!HOSTS.includes(hostname)) return "";
    if (pathname === "/watch") return searchParams.get("v") ?? "";
    return pathname.match(VIDEO_ID_PATH)?.[1] ?? "";
}